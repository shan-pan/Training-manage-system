package com.company.training.modules.interaction.service;

import com.company.training.modules.interaction.entity.StudentCourseAppraise;
import com.company.training.modules.interaction.vo.AppraiseStatisticsVO;
import com.company.training.modules.interaction.vo.AppraiseVO;
import java.util.List;

public interface StudentCourseAppraiseService {
    boolean saveAppraise(StudentCourseAppraise appraise);
    boolean updateAppraise(StudentCourseAppraise appraise);
    boolean deleteAppraise(Long id);
    StudentCourseAppraise getAppraiseById(Long id);
    List<StudentCourseAppraise> getAppraisesByCourseId(Long couId);
    StudentCourseAppraise getAppraiseByStudentAndCourse(Long stuId, Long couId);
    List<StudentCourseAppraise> getAppraisesByStudentId(Long stuId);
    List<AppraiseVO> getAppraiseVOsByCourseId(Long couId);
    List<AppraiseVO> getAppraiseVOsByStudentId(Long stuId);
    AppraiseStatisticsVO getCourseAppraiseStatistics(Long couId);

    // -------------------- Controller 用例 --------------------

    /** 当前学生提交/更新课程评价 */
    String submitAppraiseForCurrentStudent(StudentCourseAppraise appraise);

    /** 当前学生对某课程的评价 */
    StudentCourseAppraise getAppraiseForCurrentStudent(Long couId);

    /** 当前学生的全部评价 */
    List<AppraiseVO> getMyAppraisesForCurrentStudent();

    /** 当前学生删除自己的评价 */
    String deleteAppraiseForCurrentStudent(Long id);

    /** 教师查看自己课程的评价 */
    List<AppraiseVO> getAppraisesForTeacher(Long couId);

    /** 教师删除自己课程的评价 */
    boolean deleteAppraiseForTeacher(Long id);
}