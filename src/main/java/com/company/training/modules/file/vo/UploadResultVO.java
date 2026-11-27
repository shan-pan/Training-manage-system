package com.company.training.modules.file.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 上传接口统一返回结构。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadResultVO {
    private String url;
    private String name;
    private String originalName;
    private String type;
    private long size;
    private String mimeType;
}
