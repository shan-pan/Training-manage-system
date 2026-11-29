package com.company.training.modules.dashboard.vo;

import lombok.Data;

import java.util.Date;

/**
 * 最新购买记录
 */
@Data
public class LatestPurchaseVO {

    private Long id;

    /** 订单号 */
    private String orderCode;

    /** 订单金额，单位见 amountUnit */
    private Long amount;

    /** 金额单位：points（积分）/ cent（分） */
    private String amountUnit;

    /** 购买时间 */
    private Date createTime;

    /** 学生名称 */
    private String studentName;

    /** 课程名称 */
    private String courseName;

    /** 课程ID */
    private Long courseId;

    /** 课程价格 */
    private Long coursePrice;
}
