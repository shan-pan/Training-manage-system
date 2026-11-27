package com.company.training.modules.interaction.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.security.AuthUtil;
import com.company.training.common.web.Result;
import com.company.training.modules.interaction.service.StudentCourseFancyService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 提供课程点赞接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/student/fancy")
public class StudentCourseFancyController {

    @Autowired
    private StudentCourseFancyService fancyService;

    @Autowired
    private AuthUtil authUtil;

    /**
     * 添加点赞
     */
    @PostMapping("/add")
    public Result addFancy(@RequestParam Long stuId, @RequestParam Long couId,
                           HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return fancyService.addFancy(stuId, couId);
    }

    /**
     * 取消点赞
     */
    @DeleteMapping("/remove")
    public Result removeFancy(@RequestParam Long stuId, @RequestParam Long couId,
                              HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return fancyService.removeFancy(stuId, couId);
    }

    /**
     * 获取学生的点赞列表
     */
    @GetMapping("/list/{stuId}")
    public Result getFanciesByStuId(@PathVariable Long stuId, HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return fancyService.getFanciesByStuId(stuId);
    }

    /**
     * 检查点赞状态
     */
    @GetMapping("/check")
    public Result checkFancyStatus(@RequestParam Long stuId, @RequestParam Long couId,
                                   HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return fancyService.checkFancyStatus(stuId, couId);
    }

    /**
     * 获取课程点赞数量
     */
    @GetMapping("/count/{couId}")
    public Result getFancyCountByCouId(@PathVariable Long couId) {
        return fancyService.getFancyCountByCouId(couId);
    }
}
