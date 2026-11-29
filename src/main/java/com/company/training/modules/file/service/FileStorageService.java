package com.company.training.modules.file.service;

import com.company.training.modules.file.enums.FileType;
import com.company.training.modules.file.vo.UploadResultVO;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    UploadResultVO store(MultipartFile file, FileType type, Long uploaderUserId);

    /** 当前登录用户上传（视频要求教师身份） */
    UploadResultVO storeForCurrentUser(MultipartFile file, FileType type);

    /** 当前登录用户删除文件 */
    boolean deleteForCurrentUser(String apiType, String filename);

    /**
     * 删除文件：校验上传人/教师身份，并拒绝删除仍被业务表引用的文件。
     *
     * @param operatorRole 0 教师，1 学生
     */
    boolean delete(String apiType, String filename, Long operatorUserId, Integer operatorRole);

    /** 业务记录删除后调用：尽力删除物理文件，失败只记录日志。 */
    void deleteByUrlQuietly(String url);

    /** 清理超过 retentionHours 且没有被业务表引用的孤儿文件。 */
    int cleanupOrphans(int retentionHours);
}
