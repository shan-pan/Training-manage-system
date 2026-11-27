package com.company.training.modules.interaction.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.security.AuthUtil;
import com.company.training.common.web.Result;
import com.company.training.modules.interaction.service.StudentCourseCollectionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 提供课程收藏接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/student/collection")
public class StudentCourseCollectionController {

    @Autowired
    private StudentCourseCollectionService collectionService;

    @Autowired
    private AuthUtil authUtil;

    /**
     * 添加收藏
     */
    @PostMapping("/add")
    public Result addCollection(@RequestParam Long stuId, @RequestParam Long couId,
                                HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return collectionService.addCollection(stuId, couId);
    }

    /**
     * 取消收藏
     */
    @DeleteMapping("/remove")
    public Result removeCollection(@RequestParam Long stuId, @RequestParam Long couId,
                                   HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return collectionService.removeCollection(stuId, couId);
    }

    /**
     * 获取学生的收藏列表
     */
    @GetMapping("/list/{stuId}")
    public Result getCollectionsByStuId(@PathVariable Long stuId, HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return collectionService.getCollectionsByStuId(stuId);
    }

    /**
     * 检查收藏状态
     */
    @GetMapping("/check")
    public Result checkCollectionStatus(@RequestParam Long stuId, @RequestParam Long couId,
                                        HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return collectionService.checkCollectionStatus(stuId, couId);
    }

    /**
     * 获取课程收藏数量
     */
    @GetMapping("/count/{couId}")
    public Result getCollectionCount(@PathVariable Long couId) {
        return collectionService.getCollectionCountByCouId(couId);
    }
}
