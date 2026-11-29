package com.company.training.modules.student.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 购买课程请求。
 */
@Data
public class CoursePurchaseDTO {

    @NotNull(message = "课程ID不能为空")
    private Long courseId;
}
