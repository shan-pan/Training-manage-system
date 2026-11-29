package com.company.training.modules.clazz.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 批量添加学生到班级的请求参数
 */
@Data
public class BatchAddStudentsDTO {

    /**
     * 学生ID列表。
     * 通过 {@link JsonAlias} 兼容旧调用方使用的 ids / stuIds 字段名。
     */
    @NotEmpty(message = "studentIds 不能为空")
    @JsonAlias({"ids", "stuIds"})
    private List<Long> studentIds;
}
