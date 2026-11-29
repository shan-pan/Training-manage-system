package com.company.training.modules.order.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 购物车结算（批量购买）返回结果。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CheckoutVO {

    /** 是否结算成功 */
    private Boolean success;

    /** 提示信息 */
    private String message;

    /** 订单ID */
    private Long orderId;

    /** 订单编号 */
    private String orderCode;

    /** 本次消费积分 */
    private Long totalPoints;

    /** 消费后剩余积分 */
    private Long remainingPoints;
}
