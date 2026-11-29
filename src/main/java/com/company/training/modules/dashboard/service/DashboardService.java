package com.company.training.modules.dashboard.service;

import com.company.training.modules.dashboard.vo.DashboardStatsVO;
import com.company.training.modules.dashboard.vo.LatestCommentVO;
import com.company.training.modules.dashboard.vo.LatestCourseVO;
import com.company.training.modules.dashboard.vo.LatestPurchaseVO;
import com.company.training.modules.dashboard.vo.TeacherStatsVO;
import com.company.training.modules.dashboard.vo.TrendVO;

import java.util.List;

public interface DashboardService {

    /**
     * 获取统计数据
     * @return 看板统计数据
     */
    DashboardStatsVO getStats();

    /**
     * 获取最新评论（前5条）
     * @return 最新评论列表
     */
    List<LatestCommentVO> getLatestComments();

    /**
     * 获取最新课程（前5条）
     * @return 最新课程列表
     */
    List<LatestCourseVO> getLatestCourses();

    /**
     * 获取最新购买记录（前5条）
     * @return 最新购买记录列表
     */
    List<LatestPurchaseVO> getLatestPurchases();

    /** 当前教师维度统计 */
    TeacherStatsVO getTeacherStatsForCurrentTeacher();

    /** 订单 / 学生 / 签到趋势 */
    TrendVO getTrend(int days);
}
