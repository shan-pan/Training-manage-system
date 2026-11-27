package com.company.training.modules.interaction.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.interaction.entity.StudentCourseAppraise;
import com.company.training.modules.interaction.vo.AppraiseVO;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.course.service.CourseService;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.interaction.service.StudentCourseAppraiseService;
import com.company.training.common.security.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 教师端课程评价管理：查看课程全部评价、删除评价。
 */
@Slf4j
@RestController
@RequestMapping("/api/teacher/appraise")
public class TeacherAppraiseController {

    @Autowired
    private StudentCourseAppraiseService appraiseService;

    @Autowired
    private AuthUtil authUtil;

    @Autowired
    private CourseService courseService;

    @GetMapping("/course/{couId}")
    public Result<List<AppraiseVO>> getAppraisesByCourse(@PathVariable Long couId,
                                                         HttpServletRequest request) {
        requireOwnCourse(request, couId);
        return Result.success(appraiseService.getAppraiseVOsByCourseId(couId));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteAppraise(@PathVariable Long id, HttpServletRequest request) {
        StudentCourseAppraise appraise = appraiseService.getAppraiseById(id);
        if (appraise == null) {
            throw new BusinessException(404, "评价不存在");
        }
        requireOwnCourse(request, appraise.getCouId());
        return Result.success(appraiseService.deleteAppraise(id));
    }

    private void requireOwnCourse(HttpServletRequest request, Long couId) {
        Long teacherId = authUtil.currentTeacherId(request);
        Course course = courseService.getCourseById(couId);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        if (course.getTeaId() == null || !teacherId.equals(course.getTeaId())) {
            throw new BusinessException(403, "只能操作自己课程的评价");
        }
    }
}
