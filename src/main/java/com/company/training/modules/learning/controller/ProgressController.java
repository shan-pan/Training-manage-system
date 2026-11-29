package com.company.training.modules.learning.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.learning.dto.ProgressUpdateDTO;
import com.company.training.modules.learning.service.ProgressService;
import com.company.training.modules.learning.vo.ChapterProgressVO;
import com.company.training.modules.learning.vo.CourseProgressVO;
import com.company.training.modules.learning.vo.StudentProgressVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供学习进度接口。
 */
@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    @Autowired
    private ProgressService progressService;

    /** 学生上报章节学习进度 */
    @PostMapping
    public Result<Boolean> updateProgress(@Valid @RequestBody ProgressUpdateDTO dto) {
        return Result.success(progressService.updateProgressForCurrentStudent(dto));
    }

    /** 学生自己的课程进度 */
    @GetMapping("/student/{stuId}")
    public Result<List<CourseProgressVO>> getStudentCourseProgress(@PathVariable Long stuId) {
        return Result.success(progressService.getCourseProgressByStudent(stuId));
    }

    /** 学生在某课程的章节进度 */
    @GetMapping("/student/{stuId}/course/{couId}")
    public Result<List<ChapterProgressVO>> getChapterProgress(@PathVariable Long stuId,
                                                              @PathVariable Long couId) {
        return Result.success(progressService.getChapterProgress(stuId, couId));
    }

    /** 教师查看某课程的学生进度，可按班级过滤 */
    @GetMapping("/course/{couId}/students")
    public Result<List<StudentProgressVO>> getCourseStudentProgress(
            @PathVariable Long couId,
            @RequestParam(required = false) Long classId) {
        return Result.success(progressService.getStudentProgressByCourse(couId, classId));
    }
}
