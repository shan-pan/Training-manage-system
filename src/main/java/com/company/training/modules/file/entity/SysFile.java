package com.company.training.modules.file.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文件元数据。业务表仍然保存 URL，本表用于记录上传人、类型、大小、哈希和清理状态。
 */
@Data
public class SysFile {
    private Long id;
    /** 上传用户 user.id */
    private Long uploaderUserId;
    /** image / video / avatar */
    private String fileType;
    private String originalName;
    /** UUID 重命名后的文件名 */
    private String storedName;
    /** /uploads/... 访问地址 */
    private String url;
    private String mimeType;
    private Long size;
    private String sha256;
    private Integer refCount;
    /** 1 正常，0 待清理 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
}
