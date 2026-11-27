package com.company.training.modules.course.vo;

import com.company.training.modules.course.entity.Course;
import lombok.Data;

@Data
@lombok.EqualsAndHashCode(callSuper = false)
public class CourseVO extends Course {
    private String teaName;
    private String typeName;
    private String parentTypeName;
}