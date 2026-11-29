package com.company.training.modules.course.dto;

import lombok.Data;

/**
 * 课程搜索参数。
 */
@Data
public class CourseSearchDTO {

    private String keyword;

    /** 分类ID（字符串，由 Service 校验数字格式） */
    private String category;

    private String sortBy = "default";

    private Integer status;

    private Integer page = 1;

    private Integer pageSize = 10;
}
