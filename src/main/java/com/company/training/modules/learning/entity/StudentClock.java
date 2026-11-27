package com.company.training.modules.learning.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class StudentClock {
    private Long id;
    private Long stuId;
    private LocalDate checkDate;
    private Integer time;
    private LocalDateTime createTime;
    private Integer deleted;
    private LocalDateTime updateTime;
}
