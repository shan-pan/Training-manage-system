package com.company.training.modules.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 添加课程到购物车请求。
 */
@Data
public class AddToCartDTO {

    /** 课程ID */
    @NotNull(message = "课程ID不能为空")
    private Long couId;
}
