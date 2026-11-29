package com.company.training.modules.interaction.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.interaction.service.StudentCourseAppraiseService;
import com.company.training.modules.interaction.vo.AppraiseVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 教师端课程评价管理：查看课程全部评价、删除评价。
 */
@RestController
@RequestMapping("/api/teacher/appraise")
public class TeacherAppraiseController {

    @Autowired
    private StudentCourseAppraiseService appraiseService;

    @GetMapping("/course/{couId}")
    public Result<List<AppraiseVO>> getAppraisesByCourse(@PathVariable Long couId) {
        return Result.success(appraiseService.getAppraisesForTeacher(couId));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteAppraise(@PathVariable Long id) {
        return Result.success(appraiseService.deleteAppraiseForTeacher(id));
    }
}
