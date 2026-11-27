package com.company.training.modules.interaction.vo;

import com.company.training.modules.interaction.entity.StudentCourseAppraise;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class AppraiseVO extends StudentCourseAppraise {
    private String studentName;
    private String courseName;
}
