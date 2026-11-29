package com.company.training.modules.order.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 购物车批量操作请求（批量移除、结算）。
 */
@Data
public class CartBatchDTO {

    /** 课程ID列表 */
    @NotEmpty(message = "请选择要操作的课程")
    private List<Long> couIds;
}
