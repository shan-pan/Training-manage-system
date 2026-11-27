package com.company.training.modules.file.service;

import com.company.training.common.web.BusinessException;
import com.company.training.modules.file.entity.SysFile;
import com.company.training.modules.file.enums.FileType;
import com.company.training.modules.file.mapper.SysFileMapper;
import com.company.training.modules.file.service.impl.FileStorageServiceImpl;
import com.company.training.modules.file.vo.UploadResultVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FileStorageServiceImplTest {

    @Mock
    private SysFileMapper sysFileMapper;

    @InjectMocks
    private FileStorageServiceImpl service;

    @TempDir
    Path tempDir;

    private Path imageDir;
    private Path videoDir;
    private Path avatarDir;

    @BeforeEach
    void setUp() throws Exception {
        imageDir = tempDir.resolve("img");
        videoDir = tempDir.resolve("video");
        avatarDir = tempDir.resolve("avatar");
        Files.createDirectories(imageDir);
        Files.createDirectories(videoDir);
        Files.createDirectories(avatarDir);

        ReflectionTestUtils.setField(service, "imageDir", imageDir.toString());
        ReflectionTestUtils.setField(service, "videoDir", videoDir.toString());
        ReflectionTestUtils.setField(service, "avatarDir", avatarDir.toString());
        lenient().when(sysFileMapper.insert(any(SysFile.class))).thenReturn(1);
    }

    @Test
    void storeValidPngWritesFileAndMetadata() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "cover.png", "image/png", pngBytes());

        UploadResultVO result = service.store(file, FileType.IMAGE, 1001L);

        assertTrue(result.getUrl().startsWith("/uploads/img/"));
        assertTrue(result.getUrl().endsWith(".png"));
        assertTrue(Files.exists(imageDir.resolve(result.getName())));
        assertTrue(result.getSize() > 0);
        verify(sysFileMapper).insert(any(SysFile.class));
    }

    @Test
    void storeValidMp4WritesFile() throws Exception {
        byte[] head = new byte[12];
        head[4] = 'f';
        head[5] = 't';
        head[6] = 'y';
        head[7] = 'p';
        MockMultipartFile file = new MockMultipartFile(
                "file", "demo.mp4", "video/mp4", head);

        UploadResultVO result = service.store(file, FileType.VIDEO, 1001L);

        assertTrue(result.getUrl().startsWith("/uploads/video/"));
        assertTrue(Files.exists(videoDir.resolve(result.getName())));
    }

    @Test
    void storeRejectsFakeImage() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "fake.jpg", "image/jpeg", "not an image".getBytes());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.store(file, FileType.IMAGE, 1001L));

        assertEquals(400, ex.getCode());
    }

    @Test
    void storeRejectsOversizeImage() {
        byte[] big = new byte[(int) FileType.IMAGE.getMaxSize() + 1];
        MockMultipartFile file = new MockMultipartFile(
                "file", "big.jpg", "image/jpeg", big);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.store(file, FileType.IMAGE, 1001L));

        assertEquals(400, ex.getCode());
    }

    @Test
    void storeRejectsInvalidVideoMagic() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "demo.mp4", "video/mp4", "not a video".getBytes());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.store(file, FileType.VIDEO, 1001L));

        assertEquals(400, ex.getCode());
    }

    @Test
    void deleteRejectsNonOwnerStudent() throws Exception {
        Path target = imageDir.resolve("cover.png");
        Files.write(target, pngBytes());
        SysFile sysFile = sysFile(1L, 1001L, "cover.png");
        when(sysFileMapper.selectByStoredName("cover.png")).thenReturn(sysFile);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.delete("image", "cover.png", 2001L, 1));

        assertEquals(403, ex.getCode());
        assertTrue(Files.exists(target));
    }

    @Test
    void deleteRejectsReferencedFile() throws Exception {
        Path target = imageDir.resolve("cover.png");
        Files.write(target, pngBytes());
        SysFile sysFile = sysFile(1L, 1001L, "cover.png");
        when(sysFileMapper.selectByStoredName("cover.png")).thenReturn(sysFile);
        when(sysFileMapper.countReferences("/uploads/img/cover.png")).thenReturn(1);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.delete("image", "cover.png", 1001L, 0));

        assertEquals(400, ex.getCode());
        assertTrue(Files.exists(target));
    }

    @Test
    void deleteOwnerFileSuccessfully() throws Exception {
        Path target = imageDir.resolve("cover.png");
        Files.write(target, pngBytes());
        SysFile sysFile = sysFile(1L, 1001L, "cover.png");
        when(sysFileMapper.selectByStoredName("cover.png")).thenReturn(sysFile);
        when(sysFileMapper.countReferences("/uploads/img/cover.png")).thenReturn(0);

        assertTrue(service.delete("image", "cover.png", 1001L, 1));

        assertFalse(Files.exists(target));
        verify(sysFileMapper).markDeleted(1L);
    }

    @Test
    void cleanupDeletesOldUnreferencedFile() throws Exception {
        Path target = imageDir.resolve("orphan.png");
        Files.write(target, pngBytes());
        target.toFile().setLastModified(System.currentTimeMillis() - 48L * 3600_000L);
        when(sysFileMapper.countReferences(anyString())).thenReturn(0);

        int deleted = service.cleanupOrphans(24);

        assertTrue(deleted >= 1);
        assertFalse(Files.exists(target));
    }

    private SysFile sysFile(Long id, Long uploader, String storedName) {
        SysFile file = new SysFile();
        file.setId(id);
        file.setUploaderUserId(uploader);
        file.setStoredName(storedName);
        file.setUrl("/uploads/img/" + storedName);
        return file;
    }

    private byte[] pngBytes() throws Exception {
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }
}
