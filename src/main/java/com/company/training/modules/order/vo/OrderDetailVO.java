package com.company.training.modules.order.vo;

import com.company.training.modules.order.entity.StudentOrder;
import com.company.training.modules.order.entity.StudentOrderDetail;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

/**
 * 订单详情返回结果（订单信息 + 课程明细）。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderDetailVO {

    /** 订单信息 */
    private StudentOrder order;

    /** 订单课程明细 */
    private List<StudentOrderDetail> details;
}
