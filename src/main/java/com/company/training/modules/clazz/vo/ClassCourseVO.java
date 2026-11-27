package com.company.training.modules.clazz.vo;

import com.company.training.modules.course.vo.CourseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 学生班级课程：在 CourseVO 基础上补充来源班级，便于前端按班级展示。
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ClassCourseVO extends CourseVO {
    private Long classId;
    private String className;
}
