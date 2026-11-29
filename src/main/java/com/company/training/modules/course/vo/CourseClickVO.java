package com.company.training.modules.course.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 课程点击结果。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CourseClickVO {

    private Long clicks;
}
