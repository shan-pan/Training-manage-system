package com.company.training.modules.learning.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.learning.dto.ProgressUpdateDTO;
import com.company.training.modules.learning.vo.ChapterProgressVO;
import com.company.training.modules.learning.vo.CourseProgressVO;
import com.company.training.common.web.Result;
import com.company.training.modules.learning.vo.StudentProgressVO;
import com.company.training.modules.learning.service.ProgressService;
import com.company.training.common.security.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 提供学习进度接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    @Autowired
    private ProgressService progressService;

    @Autowired
    private AuthUtil authUtil;

    /** 学生上报章节学习进度 */
    @PostMapping
    public Result<Boolean> updateProgress(@Valid @RequestBody ProgressUpdateDTO dto,
                                          HttpServletRequest request) {
        Long stuId = authUtil.currentStudentId(request);
        authUtil.requireCourseAccess(request, stuId, dto.getCouId());
        return Result.success(progressService.updateProgress(dto, authUtil.currentUserId(request)));
    }

    /** 学生自己的课程进度 */
    @GetMapping("/student/{stuId}")
    public Result<List<CourseProgressVO>> getStudentCourseProgress(@PathVariable Long stuId,
                                                                   HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return Result.success(progressService.getCourseProgressByStudent(stuId));
    }

    /** 学生在某课程的章节进度 */
    @GetMapping("/student/{stuId}/course/{couId}")
    public Result<List<ChapterProgressVO>> getChapterProgress(@PathVariable Long stuId,
                                                              @PathVariable Long couId,
                                                              HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return Result.success(progressService.getChapterProgress(stuId, couId));
    }

    /** 教师查看某课程的学生进度，可按班级过滤 */
    @GetMapping("/course/{couId}/students")
    public Result<List<StudentProgressVO>> getCourseStudentProgress(
            @PathVariable Long couId,
            @RequestParam(required = false) Long classId,
            HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(progressService.getStudentProgressByCourse(couId, classId));
    }
}
