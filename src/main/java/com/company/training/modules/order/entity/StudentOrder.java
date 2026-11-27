package com.company.training.modules.order.entity;

import java.time.LocalDateTime;

import lombok.Data;
@Data
public class StudentOrder {
    private Long id;
    private String code;
    private Long stuId;
    private Long amount;
    private String amountUnit;
    private Integer status;
    private String payType;
    private LocalDateTime payTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
    
}