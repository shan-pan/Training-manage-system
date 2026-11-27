package com.company.training.modules.moderation.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ImageViolation {
    private Long id;
    private Long uid;
    private Integer role;
    private Long referenceId;
    private Integer conclusionType;
    private String imageUrl;
    private String msg;
    private Integer imageSubtypeId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
}
