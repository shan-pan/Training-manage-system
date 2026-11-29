package com.company.training.modules.order.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 购物车操作结果（移除、批量移除、清空）。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CartOperationVO {

    /** 是否操作成功 */
    private Boolean success;

    /** 提示信息 */
    private String message;

    /** 操作后购物车中课程数量 */
    private Integer cartCount;
}
