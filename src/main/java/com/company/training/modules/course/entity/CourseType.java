package com.company.training.modules.course.entity;

import lombok.Data;

import java.util.Date;
import java.util.List;
@Data
public class CourseType {
    private Long id;
    private Long parentTypeId;
    private String typeName;
    private Date createTime;
    private Integer deleted;
    private Date updateTime;

    private List<CourseType> children;

    /** 非表字段：该分类下课程数（含子分类课程） */
    private Integer courseCount;
}