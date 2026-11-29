package com.company.training.modules.order.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 购物车课程数量返回结果。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CartCountVO {

    /** 是否查询成功 */
    private Boolean success;

    /** 购物车中课程数量 */
    private Integer count;
}
