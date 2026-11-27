package com.company.training.modules.course.mapper;

import com.company.training.modules.course.entity.Course;
import com.company.training.modules.course.vo.CourseQueryVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CourseMapper {
    int deleteByPrimaryKey(Long id);

    int insert(Course record);

    Course selectByPrimaryKey(Long id);

    int updateByPrimaryKey(Course record);

    List<Course> selectByCondition(CourseQueryVO queryVO);

    int countByCondition(CourseQueryVO queryVO);

    int countByTeacherId(@Param("teacherId") Long teacherId);

    int updateChapterNum(@Param("courseId") Long courseId,
                         @Param("num") int num);

    int incrementCollectionCount(@Param("couId") Long couId, @Param("delta") int delta);

    int incrementFancyCount(@Param("couId") Long couId, @Param("delta") int delta);

    int incrementClicks(@Param("couId") Long couId);

    int incrementShareCount(@Param("couId") Long couId);

    int incrementPurchaseCount(@Param("couId") Long couId);

    /**
     * 根据课程ID查询课程详细信息
     * @param courseId 课程ID
     * @return 课程信息Map
     */
    java.util.Map<String, Object> selectCourseById(@Param("courseId") Long courseId);

}