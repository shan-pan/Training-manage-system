package com.company.training.modules.interaction.service;

import com.company.training.modules.interaction.entity.StudentCourseAppraise;
import com.company.training.modules.interaction.vo.AppraiseVO;
import java.util.List;
import java.util.Map;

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
    Map<String, Object> getCourseAppraiseStatistics(Long couId);
}