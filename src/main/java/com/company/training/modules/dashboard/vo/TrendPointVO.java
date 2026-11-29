package com.company.training.modules.dashboard.vo;

import lombok.Data;

/**
 * 趋势图上的单个数据点
 */
@Data
public class TrendPointVO {

    /** 日期，格式 yyyy-MM-dd */
    private String date;

    /** 当天数量 */
    private Long count;
}
