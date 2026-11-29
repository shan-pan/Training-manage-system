package com.company.training.modules.order.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单列表概要信息。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderSummaryVO {

    /** 订单ID */
    private Long orderId;

    /** 订单编号 */
    private String orderCode;

    /** 学生ID */
    private Long stuId;

    /** 订单金额 */
    private Long orderAmount;

    /** 金额单位：points/cent */
    private String amountUnit;

    /** 订单状态：0待支付，1已支付，2已取消，3已退款 */
    private Integer status;

    /** 支付方式 */
    private String payType;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 下单时间 */
    private LocalDateTime orderCreateTime;

    /** 学生姓名 */
    private String studentName;

    /** 课程数量 */
    private Long courseCount;

    /** 课程名称（逗号分隔） */
    private String courseNames;

    /** 单个课程名称 */
    private String courseName;
}
