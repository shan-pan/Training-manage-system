package com.company.training.modules.learning.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckinResultDTO {
    private boolean success;
    private String message;
    private Long score;
    private String clock;
    private String checkinDate;
}
