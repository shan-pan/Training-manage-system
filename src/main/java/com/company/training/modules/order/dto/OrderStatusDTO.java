package com.company.training.modules.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 订单状态变更请求：2 取消、3 退款。
 */
@Data
public class OrderStatusDTO {

    @NotNull(message = "status 不能为空")
    private Integer status;
}
