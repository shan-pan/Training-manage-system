package com.company.training.modules.order.dto;

import lombok.Data;

/**
 * 教师端订单分页查询参数。
 */
@Data
public class OrderQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    /** 订单状态，可选 */
    private Integer status;

    /** 学生ID，可选 */
    private Long stuId;
}
