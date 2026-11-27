package com.company.training.modules.learning.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StudentScoreDetail {
    private Long id;
    private Long stuId;
    private String way;
    private String detail;
    /** 本次积分变动值：正数增加，负数扣减 */
    private Long points;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
}
