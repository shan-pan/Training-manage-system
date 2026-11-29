package com.company.training.modules.order.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 检查课程是否在购物车中的返回结果。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CartCheckVO {

    /** 是否查询成功 */
    private Boolean success;

    /** 课程是否已在购物车中 */
    private Boolean inCart;
}
