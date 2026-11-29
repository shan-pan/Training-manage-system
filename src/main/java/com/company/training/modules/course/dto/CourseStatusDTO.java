package com.company.training.modules.course.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 课程上下架请求：0 草稿、1 上架、2 下架。
 */
@Data
public class CourseStatusDTO {

    @NotNull(message = "status 不能为空")
    @Min(value = 0, message = "status 只能为 0(草稿)、1(上架)、2(下架)")
    @Max(value = 2, message = "status 只能为 0(草稿)、1(上架)、2(下架)")
    private Integer status;
}
