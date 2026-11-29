package com.company.training.modules.interaction.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.interaction.entity.StudentCourseAppraise;
import com.company.training.modules.interaction.service.StudentCourseAppraiseService;
import com.company.training.modules.interaction.vo.AppraiseStatisticsVO;
import com.company.training.modules.interaction.vo.AppraiseVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供学生课程评价接口。
 */
@RestController
@RequestMapping("/api/student-course-appraise")
public class StudentCourseAppraiseController {

    @Autowired
    private StudentCourseAppraiseService studentCourseAppraiseService;

    /** 获取课程的所有评价 */
    @GetMapping("/course/{couId}")
    public Result<List<AppraiseVO>> getAppraisesByCourseId(@PathVariable Long couId) {
        return Result.success(studentCourseAppraiseService.getAppraiseVOsByCourseId(couId));
    }

    /** 获取课程评价统计信息（平均分、总数、评价列表） */
    @GetMapping("/course/{couId}/statistics")
    public Result<AppraiseStatisticsVO> getCourseAppraiseStatistics(@PathVariable Long couId) {
        return Result.success(studentCourseAppraiseService.getCourseAppraiseStatistics(couId));
    }

    /** 获取当前学生对特定课程的评价 */
    @GetMapping("/student-course")
    public Result<StudentCourseAppraise> getAppraiseByStudentAndCourse(@RequestParam Long couId) {
        return Result.success(studentCourseAppraiseService.getAppraiseForCurrentStudent(couId));
    }

    /** 当前学生提交课程评价 */
    @PostMapping("/submit")
    public Result<String> submitAppraise(@RequestBody StudentCourseAppraise appraise) {
        return Result.success(studentCourseAppraiseService.submitAppraiseForCurrentStudent(appraise));
    }

    /** 获取当前学生的所有评价 */
    @GetMapping("/my-appraises")
    public Result<List<AppraiseVO>> getMyAppraises() {
        return Result.success(studentCourseAppraiseService.getMyAppraisesForCurrentStudent());
    }

    /** 当前学生删除评价 */
    @DeleteMapping("/{id}")
    public Result<String> deleteAppraise(@PathVariable Long id) {
        return Result.success(studentCourseAppraiseService.deleteAppraiseForCurrentStudent(id));
    }
}
