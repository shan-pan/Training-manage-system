package com.company.training.modules.dashboard.vo;

import lombok.Data;

import java.util.List;

/**
 * 订单 / 新增学生 / 签到趋势
 */
@Data
public class TrendVO {

    /** 订单趋势 */
    private List<TrendPointVO> orders;

    /** 新增学生趋势 */
    private List<TrendPointVO> students;

    /** 签到趋势 */
    private List<TrendPointVO> checkins;
}
