package com.company.training.modules.order.entity;

import java.time.LocalDateTime;

import lombok.Data;
@Data
public class StudentOrderDetail {
    private Long id;
    private Long orderId;
    private Long couId;
    private Long couPrice;
    private String couPic;
    private String teaName;
    private String couName;
    private String courseName; // 课程名称（非表字段）
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
}