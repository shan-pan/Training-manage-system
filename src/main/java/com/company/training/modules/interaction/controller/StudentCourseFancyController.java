package com.company.training.modules.interaction.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.interaction.service.StudentCourseFancyService;
import com.company.training.modules.interaction.vo.CourseFancyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供课程点赞接口。
 */
@RestController
@RequestMapping("/api/student/fancy")
public class StudentCourseFancyController {

    @Autowired
    private StudentCourseFancyService fancyService;

    /** 添加点赞 */
    @PostMapping("/add")
    public Result<String> addFancy(@RequestParam Long couId) {
        return Result.success(fancyService.addFancy(couId));
    }

    /** 取消点赞 */
    @DeleteMapping("/remove")
    public Result<String> removeFancy(@RequestParam Long couId) {
        return Result.success(fancyService.removeFancy(couId));
    }

    /** 获取学生的点赞列表 */
    @GetMapping("/list/{stuId}")
    public Result<List<CourseFancyVO>> getFancies(@PathVariable Long stuId) {
        return Result.success(fancyService.getFancies(stuId));
    }

    /** 检查点赞状态 */
    @GetMapping("/check")
    public Result<Boolean> checkFancyStatus(@RequestParam Long couId) {
        return Result.success(fancyService.checkForCurrentStudent(couId));
    }

    /** 获取课程点赞数量 */
    @GetMapping("/count/{couId}")
    public Result<Integer> getFancyCount(@PathVariable Long couId) {
        return Result.success(fancyService.getFancyCountByCouId(couId));
    }
}
