package com.company.training.modules.learning.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class StudentCheckDateDTO {
    private Long stuId;
    private LocalDate checkDate;
}
