package com.company.training.modules.moderation.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ContextViolation {
    private Long id;
    private Long uid;
    private Integer role;
    private Long referenceId;
    private Integer conclusionType;
    private Integer contextSubtypeId;
    private String msg;
    private String keyword;
    private String context;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
}
