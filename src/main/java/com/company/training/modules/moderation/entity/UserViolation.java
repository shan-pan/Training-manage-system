package com.company.training.modules.moderation.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserViolation {
    private Long id;
    private Long uid;
    private Integer violations;
    private Integer mushin;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
}
