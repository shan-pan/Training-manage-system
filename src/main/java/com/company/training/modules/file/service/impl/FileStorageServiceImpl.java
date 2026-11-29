package com.company.training.modules.file.service.impl;

import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.auth.entity.User;
import com.company.training.modules.file.entity.SysFile;
import com.company.training.modules.file.enums.FileType;
import com.company.training.modules.file.mapper.SysFileMapper;
import com.company.training.modules.file.service.FileStorageService;
import com.company.training.modules.file.vo.UploadResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;

/**
 * 本地文件存储实现：类型/大小/文件头校验、图片重新编码、元数据落库、引用检查与孤儿清理。
 */
@Slf4j
@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final int MAX_EXTENSION_LENGTH = 10;
    private static final int BUFFER_SIZE = 8192;
    private static final int DEFAULT_RETENTION_HOURS = 24;

    @Autowired
    private SysFileMapper sysFileMapper;

    @Autowired
    private AuthUtil authUtil;

    @Value("${file.upload.image-dir:uploads/img}")
    private String imageDir;

    @Value("${file.upload.video-dir:uploads/video}")
    private String videoDir;

    @Value("${file.upload.avatar-dir:uploads/avatar}")
    private String avatarDir;

    @Override
    public UploadResultVO store(MultipartFile file, FileType type, Long uploaderUserId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "上传文件不能为空");
        }
        String originalName = file.getOriginalFilename();
        if (!StringUtils.hasText(originalName) || !originalName.contains(".")) {
            throw new BusinessException(400, "文件名或扩展名不能为空");
        }
        String extension = extension(originalName);
        if (!type.getAllowedExtensions().contains(extension)) {
            throw new BusinessException(400, "不支持的文件格式: " + extension);
        }
        if (file.getSize() > type.getMaxSize()) {
            throw new BusinessException(400, "文件大小不能超过" + (type.getMaxSize() / 1024 / 1024) + "MB");
        }

        String contentType = file.getContentType();
        if (StringUtils.hasText(contentType)
                && !"application/octet-stream".equalsIgnoreCase(contentType)) {
            String lower = contentType.toLowerCase(Locale.ROOT);
            if (type.isImage() && !lower.startsWith("image/")) {
                throw new BusinessException(400, "文件类型与图片格式不匹配");
            }
            if (!type.isImage() && !lower.startsWith("video/")) {
                throw new BusinessException(400, "文件类型与视频格式不匹配");
            }
        }

        File dir = ensureDirectory(type);
        String storedName = UUID.randomUUID().toString() + "." + extension;
        File dest = new File(dir, storedName);
        try {
            dest = dest.getCanonicalFile();
            if (!dest.getParentFile().getCanonicalPath().equals(dir.getCanonicalPath())) {
                throw new BusinessException(400, "文件路径不合法");
            }

            if (type.isImage()) {
                writeImage(file, dest, extension, type);
            } else {
                validateVideoMagic(file);
                file.transferTo(dest);
            }
            if (!dest.exists() || dest.length() == 0) {
                throw new IOException("文件保存失败");
            }

            SysFile record = new SysFile();
            record.setUploaderUserId(uploaderUserId);
            record.setFileType(type.getApiType());
            record.setOriginalName(truncate(originalName, 255));
            record.setStoredName(storedName);
            record.setUrl(type.getUrlPrefix() + storedName);
            record.setMimeType(mimeType(contentType, extension));
            record.setSize(dest.length());
            record.setSha256(sha256(dest));
            record.setRefCount(0);
            record.setStatus(1);
            sysFileMapper.insert(record);

            log.info("文件上传成功: type={}, uploader={}, name={}, size={}, url={}",
                    type.getApiType(), uploaderUserId, storedName, dest.length(), record.getUrl());
            return new UploadResultVO(record.getUrl(), storedName, originalName,
                    type.getApiType(), dest.length(), record.getMimeType());
        } catch (BusinessException e) {
            deleteQuietly(dest);
            throw e;
        } catch (Exception e) {
            deleteQuietly(dest);
            log.error("文件上传失败: type={}, name={}", type.getApiType(), originalName, e);
            throw new BusinessException(500, "文件上传失败");
        }
    }

    @Override
    public boolean delete(String apiType, String filename, Long operatorUserId, Integer operatorRole) {
        FileType type = FileType.fromApiType(apiType);
        validateFilename(filename);
        File target = resolveTarget(type, filename);
        String url = type.getUrlPrefix() + filename;

        SysFile existing = sysFileMapper.selectByStoredName(filename);
        if (existing != null) {
            boolean owner = operatorUserId != null && operatorUserId.equals(existing.getUploaderUserId());
            boolean teacher = operatorRole != null && operatorRole == 0;
            if (!owner && !teacher) {
                throw new BusinessException(403, "只能删除自己上传的文件");
            }
        } else if (operatorRole == null || operatorRole != 0) {
            // 无元数据的文件仅教师可清理
            throw new BusinessException(403, "无权删除该文件");
        }

        if (sysFileMapper.countReferences(url) > 0) {
            throw new BusinessException(400, "文件仍被课程/资讯/话题等业务使用，无法删除");
        }
        if (!target.exists() || !target.isFile()) {
            throw new BusinessException(404, "文件不存在");
        }

        boolean deleted = target.delete();
        if (existing != null) {
            sysFileMapper.markDeleted(existing.getId());
        }
        log.info("删除文件: type={}, filename={}, operator={}, success={}",
                apiType, filename, operatorUserId, deleted);
        return deleted;
    }

    @Override
    public void deleteByUrlQuietly(String url) {
        if (!StringUtils.hasText(url)) {
            return;
        }
        try {
            FileType type = typeFromUrl(url);
            if (type == null) {
                return;
            }
            String filename = url.substring(type.getUrlPrefix().length());
            validateFilename(filename);
            if (sysFileMapper.countReferences(url) > 0) {
                return;
            }
            File target = resolveTarget(type, filename);
            if (target.exists() && target.isFile()) {
                target.delete();
            }
            SysFile existing = sysFileMapper.selectByStoredName(filename);
            if (existing != null) {
                sysFileMapper.markDeleted(existing.getId());
            }
            log.info("清理业务文件: type={}, filename={}", type.getApiType(), filename);
        } catch (Exception e) {
            log.warn("清理业务文件失败: url={}", url, e);
        }
    }

    @Override
    public int cleanupOrphans(int retentionHours) {
        int hours = retentionHours > 0 ? retentionHours : DEFAULT_RETENTION_HOURS;
        long cutoff = System.currentTimeMillis() - hours * 3600_000L;
        int deleted = 0;

        for (FileType type : FileType.values()) {
            File[] files = new File(dirFor(type)).listFiles();
            if (files == null) {
                continue;
            }
            for (File file : files) {
                if (!file.isFile()) {
                    continue;
                }
                long lastModified = file.lastModified();
                if (lastModified <= 0 || lastModified > cutoff) {
                    continue;
                }
                String url = type.getUrlPrefix() + file.getName();
                try {
                    if (sysFileMapper.countReferences(url) > 0) {
                        continue;
                    }
                    if (file.delete()) {
                        SysFile existing = sysFileMapper.selectByStoredName(file.getName());
                        if (existing != null) {
                            sysFileMapper.markDeleted(existing.getId());
                        }
                        deleted++;
                    }
                } catch (Exception e) {
                    log.warn("清理孤儿文件失败: url={}", url, e);
                }
            }
        }
        log.info("孤儿文件清理完成: retentionHours={}, deleted={}", hours, deleted);
        return deleted;
    }

    private void writeImage(MultipartFile file, File dest, String extension, FileType type) throws IOException {
        checkImageDimensions(file, type);
        BufferedImage image;
        try (InputStream in = file.getInputStream()) {
            image = ImageIO.read(in);
        }
        if (image == null) {
            throw new BusinessException(400, "文件不是有效图片");
        }

        if ("jpg".equals(extension) || "jpeg".equals(extension) || "png".equals(extension)) {
            BufferedImage target = image;
            if (("jpg".equals(extension) || "jpeg".equals(extension))
                    && image.getType() != BufferedImage.TYPE_INT_RGB) {
                target = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics = target.createGraphics();
                try {
                    graphics.setColor(Color.WHITE);
                    graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
                    graphics.drawImage(image, 0, 0, null);
                } finally {
                    graphics.dispose();
                }
            }
            String format = "jpeg".equals(extension) ? "jpg" : extension;
            if (!ImageIO.write(target, format, dest)) {
                throw new BusinessException(500, "图片保存失败");
            }
        } else {
            // GIF/BMP 保留原始文件，避免破坏动图或位图格式
            file.transferTo(dest);
        }
    }

    private void checkImageDimensions(MultipartFile file, FileType type) throws IOException {
        try (InputStream in = file.getInputStream();
             ImageInputStream imageInput = ImageIO.createImageInputStream(in)) {
            if (imageInput == null) {
                throw new BusinessException(400, "文件不是有效图片");
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) {
                throw new BusinessException(400, "文件不是有效图片");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (type.getMaxWidth() > 0
                        && (width > type.getMaxWidth() || height > type.getMaxHeight())) {
                    throw new BusinessException(400,
                            "图片尺寸不能超过" + type.getMaxWidth() + "x" + type.getMaxHeight());
                }
            } finally {
                reader.dispose();
            }
        }
    }

    private void validateVideoMagic(MultipartFile file) throws IOException {
        byte[] head;
        try (InputStream in = file.getInputStream()) {
            head = in.readNBytes(12);
        }
        boolean mp4 = head.length >= 8
                && head[4] == 'f' && head[5] == 't' && head[6] == 'y' && head[7] == 'p';
        boolean webm = head.length >= 4
                && (head[0] & 0xFF) == 0x1A && (head[1] & 0xFF) == 0x45
                && (head[2] & 0xFF) == 0xDF && (head[3] & 0xFF) == 0xA3;
        boolean avi = head.length >= 12
                && head[0] == 'R' && head[1] == 'I' && head[2] == 'F' && head[3] == 'F'
                && head[8] == 'A' && head[9] == 'V' && head[10] == 'I' && head[11] == ' ';
        if (!mp4 && !webm && !avi) {
            throw new BusinessException(400, "文件内容不是有效的视频格式");
        }
    }

    private File ensureDirectory(FileType type) {
        File dir = new File(dirFor(type));
        if (!dir.exists() && !dir.mkdirs() && !dir.exists()) {
            throw new BusinessException(500, "无法创建上传目录");
        }
        if (!dir.isDirectory() || !dir.canWrite()) {
            throw new BusinessException(500, "上传目录无效或不可写");
        }
        try {
            return dir.getCanonicalFile();
        } catch (IOException e) {
            throw new BusinessException(500, "上传目录配置错误");
        }
    }

    private String dirFor(FileType type) {
        return switch (type) {
            case IMAGE -> imageDir;
            case VIDEO -> videoDir;
            case AVATAR -> avatarDir;
        };
    }

    private FileType typeFromUrl(String url) {
        for (FileType type : FileType.values()) {
            if (url.startsWith(type.getUrlPrefix())) {
                return type;
            }
        }
        return null;
    }

    private File resolveTarget(FileType type, String filename) {
        try {
            File base = new File(dirFor(type)).getCanonicalFile();
            File target = new File(base, filename).getCanonicalFile();
            if (!target.getPath().startsWith(base.getPath() + File.separator)) {
                throw new BusinessException(400, "文件路径不合法");
            }
            return target;
        } catch (IOException e) {
            throw new BusinessException(400, "文件路径不合法");
        }
    }

    private void validateFilename(String filename) {
        if (!StringUtils.hasText(filename)
                || filename.length() > 100
                || !filename.matches("[A-Za-z0-9._-]+")) {
            throw new BusinessException(400, "文件名不合法");
        }
    }

    private String extension(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            throw new BusinessException(400, "文件缺少扩展名");
        }
        String extension = filename.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (extension.length() > MAX_EXTENSION_LENGTH) {
            throw new BusinessException(400, "文件扩展名过长");
        }
        return extension;
    }

    private String mimeType(String contentType, String extension) {
        if (StringUtils.hasText(contentType)) {
            return contentType;
        }
        return switch (extension) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            case "bmp" -> "image/bmp";
            case "mp4" -> "video/mp4";
            case "webm" -> "video/webm";
            case "mov" -> "video/quicktime";
            case "avi" -> "video/x-msvideo";
            default -> "application/octet-stream";
        };
    }

    private String sha256(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (byte b : digest.digest()) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    private void deleteQuietly(File file) {
        try {
            if (file != null && file.exists()) {
                file.delete();
            }
        } catch (Exception e) {
            log.warn("回滚文件失败: {}", file, e);
        }
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }

    @Override
    public UploadResultVO storeForCurrentUser(MultipartFile file, FileType type) {
        if (type == FileType.VIDEO) {
            authUtil.requireTeacher();
        }
        User user = authUtil.currentUser();
        return store(file, type, user.getId());
    }

    @Override
    public boolean deleteForCurrentUser(String apiType, String filename) {
        User user = authUtil.currentUser();
        return delete(apiType, filename, user.getId(), user.getRole());
    }
}
