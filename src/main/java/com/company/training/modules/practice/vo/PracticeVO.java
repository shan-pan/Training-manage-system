package com.company.training.modules.practice.vo;

import com.company.training.modules.practice.entity.Practice;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class PracticeVO extends Practice {
    private String courseName;
    private Integer signupCount;
}
