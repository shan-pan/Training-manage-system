package com.company.training.modules.dashboard.vo;

import lombok.Data;

/**
 * 教师维度看板统计
 */
@Data
public class TeacherStatsVO {

    /** 课程数 */
    private Long courseCount;

    /** 学生数 */
    private Long studentCount;

    /** 订单数 */
    private Long orderCount;

    /** 收入（单位：元） */
    private Long revenue;
}
