package com.company.training.modules.dashboard.mapper;

import com.company.training.modules.dashboard.vo.LatestCommentVO;
import com.company.training.modules.dashboard.vo.LatestCourseVO;
import com.company.training.modules.dashboard.vo.LatestPurchaseVO;
import com.company.training.modules.dashboard.vo.TrendPointVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DashboardMapper {
    
    /**
     * 获取资讯文章总数
     * @return 资讯文章总数
     */
    Long getInformationCount();
    
    /**
     * 获取课程总数
     * @return 课程总数
     */
    Long getCourseCount();
    
    /**
     * 获取评论总数
     * @return 评论总数
     */
    Long getCommentCount();
    
    /**
     * 获取学生总数
     * @return 学生总数
     */
    Long getStudentCount();
    
    /**
     * 获取最新评论（前5条）
     * @param limit 限制条数
     * @return 最新评论列表
     */
    List<LatestCommentVO> getLatestComments(@Param("limit") int limit);
    
    /**
     * 获取最新课程（前5条）
     * @param limit 限制条数
     * @return 最新课程列表
     */
    List<LatestCourseVO> getLatestCourses(@Param("limit") int limit);
    
    /**
     * 获取最新购买记录（前5条）
     * @param limit 限制条数
     * @return 最新购买记录列表
     */
    List<LatestPurchaseVO> getLatestPurchases(@Param("limit") int limit);

    Long getTeacherCourseCount(@Param("teaId") Long teaId);

    Long getTeacherStudentCount(@Param("teaId") Long teaId);

    Long getTeacherOrderCount(@Param("teaId") Long teaId);

    Long getTeacherRevenue(@Param("teaId") Long teaId);

    List<TrendPointVO> getOrderTrend(@Param("days") int days);

    List<TrendPointVO> getStudentTrend(@Param("days") int days);

    List<TrendPointVO> getCheckinTrend(@Param("days") int days);
}