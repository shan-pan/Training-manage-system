package com.company.training.modules.dashboard.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.modules.dashboard.mapper.DashboardMapper;
import com.company.training.modules.dashboard.service.DashboardService;
import com.company.training.modules.dashboard.vo.DashboardStatsVO;
import com.company.training.modules.dashboard.vo.LatestCommentVO;
import com.company.training.modules.dashboard.vo.LatestCourseVO;
import com.company.training.modules.dashboard.vo.LatestPurchaseVO;
import com.company.training.modules.dashboard.vo.TeacherStatsVO;
import com.company.training.modules.dashboard.vo.TrendVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private DashboardMapper dashboardMapper;

    @Autowired
    private AuthUtil authUtil;

    @Override
    public DashboardStatsVO getStats() {
        authUtil.requireTeacher();
        DashboardStatsVO stats = new DashboardStatsVO();

        // 获取各项统计数据
        stats.setInformationCount(zero(dashboardMapper.getInformationCount()));
        stats.setCourseCount(zero(dashboardMapper.getCourseCount()));
        stats.setCommentCount(zero(dashboardMapper.getCommentCount()));
        stats.setStudentCount(zero(dashboardMapper.getStudentCount()));

        return stats;
    }

    @Override
    public List<LatestCommentVO> getLatestComments() {
        authUtil.requireTeacher();
        return dashboardMapper.getLatestComments(5);
    }

    @Override
    public List<LatestCourseVO> getLatestCourses() {
        authUtil.requireTeacher();
        return dashboardMapper.getLatestCourses(5);
    }

    @Override
    public List<LatestPurchaseVO> getLatestPurchases() {
        authUtil.requireTeacher();
        return dashboardMapper.getLatestPurchases(5);
    }

    @Override
    public TeacherStatsVO getTeacherStatsForCurrentTeacher() {
        Long teacherId = authUtil.currentTeacherId();
        TeacherStatsVO stats = new TeacherStatsVO();
        stats.setCourseCount(zero(dashboardMapper.getTeacherCourseCount(teacherId)));
        stats.setStudentCount(zero(dashboardMapper.getTeacherStudentCount(teacherId)));
        stats.setOrderCount(zero(dashboardMapper.getTeacherOrderCount(teacherId)));
        stats.setRevenue(zero(dashboardMapper.getTeacherRevenue(teacherId)));
        return stats;
    }

    @Override
    public TrendVO getTrend(int days) {
        authUtil.requireTeacher();
        days = Math.max(1, Math.min(days, 90));
        TrendVO trend = new TrendVO();
        trend.setOrders(dashboardMapper.getOrderTrend(days));
        trend.setStudents(dashboardMapper.getStudentTrend(days));
        trend.setCheckins(dashboardMapper.getCheckinTrend(days));
        return trend;
    }

    private Long zero(Long value) {
        return value == null ? 0L : value;
    }
}
