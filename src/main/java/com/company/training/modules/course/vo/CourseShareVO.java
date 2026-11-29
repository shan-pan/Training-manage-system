package com.company.training.modules.course.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 课程分享结果。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CourseShareVO {

    private Long shareCount;
}
