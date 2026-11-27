package com.company.training.modules.course.service;

import com.company.training.modules.course.entity.Course;
import com.company.training.modules.course.entity.CourseType;
import com.company.training.modules.course.vo.CourseQueryVO;
import com.company.training.modules.course.vo.CourseVO;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface CourseService {
    PageInfo<CourseVO> getCourseList(CourseQueryVO queryVO);

    Course getCourseById(Long id);

    boolean saveCourse(Course course);

    boolean updateCourse(Course course);

    boolean deleteCourse(Long id);

    List<CourseType> getCourseTypeTree();

    boolean updateChapterNum(Long courseId, int num);
}