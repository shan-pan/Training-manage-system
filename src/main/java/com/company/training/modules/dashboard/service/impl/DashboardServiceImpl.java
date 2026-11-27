package com.company.training.modules.dashboard.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.dashboard.mapper.DashboardMapper;
import com.company.training.modules.dashboard.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class DashboardServiceImpl implements DashboardService {
    
    @Autowired
    private DashboardMapper dashboardMapper;
    
    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 获取各项统计数据
        Long informationCount = dashboardMapper.getInformationCount();
        Long courseCount = dashboardMapper.getCourseCount();
        Long commentCount = dashboardMapper.getCommentCount();
        Long studentCount = dashboardMapper.getStudentCount();
        
        stats.put("informationCount", informationCount != null ? informationCount : 0L);
        stats.put("courseCount", courseCount != null ? courseCount : 0L);
        stats.put("commentCount", commentCount != null ? commentCount : 0L);
        stats.put("studentCount", studentCount != null ? studentCount : 0L);
        
        return stats;
    }
    
    @Override
    public List<Map<String, Object>> getLatestComments() {
        return dashboardMapper.getLatestComments(5);
    }
    
    @Override
    public List<Map<String, Object>> getLatestCourses() {
        return dashboardMapper.getLatestCourses(5);
    }
    
    @Override
    public List<Map<String, Object>> getLatestPurchases() {
        return dashboardMapper.getLatestPurchases(5);
    }

    @Override
    public Map<String, Object> getTeacherStats(Long teacherId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("courseCount", zero(dashboardMapper.getTeacherCourseCount(teacherId)));
        stats.put("studentCount", zero(dashboardMapper.getTeacherStudentCount(teacherId)));
        stats.put("orderCount", zero(dashboardMapper.getTeacherOrderCount(teacherId)));
        stats.put("revenue", zero(dashboardMapper.getTeacherRevenue(teacherId)));
        return stats;
    }

    @Override
    public Map<String, Object> getTrend(int days) {
        Map<String, Object> trend = new HashMap<>();
        trend.put("orders", dashboardMapper.getOrderTrend(days));
        trend.put("students", dashboardMapper.getStudentTrend(days));
        trend.put("checkins", dashboardMapper.getCheckinTrend(days));
        return trend;
    }

    private Long zero(Long value) {
        return value == null ? 0L : value;
    }
}
