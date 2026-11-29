package com.company.training.modules.order.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 添加课程到购物车的返回结果。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AddToCartVO {

    /** 是否添加成功 */
    private Boolean success;

    /** 提示信息 */
    private String message;

    /** 当前购物车中课程数量 */
    private Integer cartCount;

    /** 加购成功的课程信息 */
    private CartCourseVO courseInfo;
}
