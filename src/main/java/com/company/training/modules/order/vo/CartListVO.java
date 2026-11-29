package com.company.training.modules.order.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

/**
 * 购物车列表返回结果。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CartListVO {

    /** 是否查询成功 */
    private Boolean success;

    /** 购物车课程列表 */
    private List<CartItemVO> data;

    /** 购物车中课程数量 */
    private Integer count;
}
