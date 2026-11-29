package com.company.training.modules.dashboard.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.dashboard.service.DashboardService;
import com.company.training.modules.dashboard.vo.DashboardStatsVO;
import com.company.training.modules.dashboard.vo.LatestCommentVO;
import com.company.training.modules.dashboard.vo.LatestCourseVO;
import com.company.training.modules.dashboard.vo.LatestPurchaseVO;
import com.company.training.modules.dashboard.vo.TeacherStatsVO;
import com.company.training.modules.dashboard.vo.TrendVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供看板统计接口
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /** 教师维度看板 */
    @GetMapping("/teacher/stats")
    public Result<TeacherStatsVO> getTeacherStats() {
        return Result.success(dashboardService.getTeacherStatsForCurrentTeacher());
    }

    /** 订单 / 学生 / 签到趋势 */
    @GetMapping("/trend")
    public Result<TrendVO> getTrend(@RequestParam(defaultValue = "7") int days) {
        return Result.success(dashboardService.getTrend(days));
    }

    /** 获取统计数据 */
    @GetMapping("/stats")
    public Result<DashboardStatsVO> getStats() {
        return Result.success(dashboardService.getStats());
    }

    /** 获取最新评论 */
    @GetMapping("/latest-comments")
    public Result<List<LatestCommentVO>> getLatestComments() {
        return Result.success(dashboardService.getLatestComments());
    }

    /** 获取最新课程 */
    @GetMapping("/latest-courses")
    public Result<List<LatestCourseVO>> getLatestCourses() {
        return Result.success(dashboardService.getLatestCourses());
    }

    /** 获取最新购买记录 */
    @GetMapping("/latest-purchases")
    public Result<List<LatestPurchaseVO>> getLatestPurchases() {
        return Result.success(dashboardService.getLatestPurchases());
    }
}
