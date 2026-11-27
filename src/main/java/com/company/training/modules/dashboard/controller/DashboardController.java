package com.company.training.modules.dashboard.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.security.AuthUtil;
import com.company.training.common.web.Result;
import com.company.training.modules.dashboard.service.DashboardService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 提供看板统计接口
 */
@Slf4j
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private AuthUtil authUtil;

    /** 教师维度看板 */
    @GetMapping("/teacher/stats")
    public Result<Map<String, Object>> getTeacherStats(HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(dashboardService.getTeacherStats(authUtil.currentTeacherId(request)));
    }

    /** 订单 / 学生 / 签到趋势 */
    @GetMapping("/trend")
    public Result<Map<String, Object>> getTrend(@RequestParam(defaultValue = "7") int days,
                                                HttpServletRequest request) {
        authUtil.requireTeacher(request);
        int safeDays = Math.max(1, Math.min(days, 90));
        return Result.success(dashboardService.getTrend(safeDays));
    }
    
    // 获取统计数据
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats(HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(dashboardService.getStats());
    }

    // 获取最新评论
    @GetMapping("/latest-comments")
    public Result<List<Map<String, Object>>> getLatestComments(HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(dashboardService.getLatestComments());
    }

    // 获取最新课程
    @GetMapping("/latest-courses")
    public Result<List<Map<String, Object>>> getLatestCourses(HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(dashboardService.getLatestCourses());
    }

    // 获取最新购买记录
    @GetMapping("/latest-purchases")
    public Result<List<Map<String, Object>>> getLatestPurchases(HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(dashboardService.getLatestPurchases());
    }
}
