package com.company.training.modules.practice.vo;

import com.company.training.modules.practice.entity.StudentPractice;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class StudentPracticeVO extends StudentPractice {
    private String studentName;
    private Long stuScore;
    private String praName;
}
