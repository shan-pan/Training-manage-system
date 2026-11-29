package com.company.training.modules.dashboard.vo;

import lombok.Data;

/**
 * 看板统计数据
 */
@Data
public class DashboardStatsVO {

    /** 资讯总数 */
    private Long informationCount;

    /** 课程总数 */
    private Long courseCount;

    /** 评论总数 */
    private Long commentCount;

    /** 学生总数 */
    private Long studentCount;
}
