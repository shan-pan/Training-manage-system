package com.company.training.modules.course.service;

import com.company.training.modules.course.dto.CourseSearchDTO;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.course.entity.CourseType;
import com.company.training.modules.course.vo.CourseClickVO;
import com.company.training.modules.course.vo.CourseDetailVO;
import com.company.training.modules.course.vo.CourseQueryVO;
import com.company.training.modules.course.vo.CourseShareVO;
import com.company.training.modules.course.vo.CourseVO;
import com.company.training.modules.student.entity.Student;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface CourseService {

    // -------------------- 内部领域方法 --------------------

    PageInfo<CourseVO> getCourseList(CourseQueryVO queryVO);

    CourseVO getCourseById(Long id);

    boolean saveCourse(Course course);

    boolean updateCourse(Course course);

    boolean deleteCourse(Long id);

    List<CourseType> getCourseTypeTree();

    boolean updateChapterNum(Long courseId, int num);

    // -------------------- Controller 用例 --------------------

    /** 课程搜索（含热门搜索记录） */
    PageInfo<CourseVO> searchCourses(CourseSearchDTO dto);

    /** 热门搜索词 */
    List<String> getHotSearches();

    /** 课程详情（学生端传 stuId，教师端不传；学生端计入点击量） */
    CourseDetailVO getCourseDetailForCurrentUser(Long courseId, Long stuId);

    /** 显式记录点击 */
    CourseClickVO recordClick(Long courseId);

    /** 分享 +1 */
    CourseShareVO share(Long courseId);

    /** 当前教师查看自己课程的学生名单 */
    List<Student> getStudentsForCurrentTeacher(Long courseId);

    /** 当前教师创建课程 */
    boolean createCourseForCurrentTeacher(Course course);

    /** 当前教师更新自己的课程 */
    boolean updateCourseForCurrentTeacher(Course course);

    /** 当前教师删除自己的课程 */
    boolean deleteCourseForCurrentTeacher(Long id);

    /** 当前教师修改自己课程的上下架状态 */
    boolean updateStatusForCurrentTeacher(Long id, Integer status);
}
