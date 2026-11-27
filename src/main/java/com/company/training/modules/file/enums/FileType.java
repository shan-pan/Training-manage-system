package com.company.training.modules.file.enums;

import com.company.training.common.web.BusinessException;

import java.util.Arrays;
import java.util.Set;

/**
 * 上传文件类型及对应限制。URL 前缀与默认上传目录保持一致。
 */
public enum FileType {
    IMAGE("image", "/uploads/img/", Set.of("jpg", "jpeg", "png", "gif"),
            5L * 1024 * 1024, 12000, 12000, true),
    VIDEO("video", "/uploads/video/", Set.of("mp4", "webm", "mov", "avi"),
            500L * 1024 * 1024, 0, 0, false),
    AVATAR("avatar", "/uploads/avatar/", Set.of("jpg", "jpeg", "png", "gif", "bmp"),
            2L * 1024 * 1024, 4096, 4096, true);

    private final String apiType;
    private final String urlPrefix;
    private final Set<String> allowedExtensions;
    private final long maxSize;
    private final int maxWidth;
    private final int maxHeight;
    private final boolean image;

    FileType(String apiType, String urlPrefix, Set<String> allowedExtensions,
             long maxSize, int maxWidth, int maxHeight, boolean image) {
        this.apiType = apiType;
        this.urlPrefix = urlPrefix;
        this.allowedExtensions = allowedExtensions;
        this.maxSize = maxSize;
        this.maxWidth = maxWidth;
        this.maxHeight = maxHeight;
        this.image = image;
    }

    public String getApiType() {
        return apiType;
    }

    public String getUrlPrefix() {
        return urlPrefix;
    }

    public Set<String> getAllowedExtensions() {
        return allowedExtensions;
    }

    public long getMaxSize() {
        return maxSize;
    }

    public int getMaxWidth() {
        return maxWidth;
    }

    public int getMaxHeight() {
        return maxHeight;
    }

    public boolean isImage() {
        return image;
    }

    public static FileType fromApiType(String apiType) {
        return Arrays.stream(values())
                .filter(type -> type.apiType.equalsIgnoreCase(apiType))
                .findFirst()
                .orElseThrow(() -> new BusinessException(400, "不支持的文件类型: " + apiType));
    }
}
