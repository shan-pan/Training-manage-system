package com.company.training.modules.interaction.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.interaction.service.StudentCourseCollectionService;
import com.company.training.modules.interaction.vo.CourseCollectionVO;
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
 * 提供课程收藏接口。
 */
@RestController
@RequestMapping("/api/student/collection")
public class StudentCourseCollectionController {

    @Autowired
    private StudentCourseCollectionService collectionService;

    /** 添加收藏 */
    @PostMapping("/add")
    public Result<String> addCollection(@RequestParam Long couId) {
        return Result.success(collectionService.addCollection(couId));
    }

    /** 取消收藏 */
    @DeleteMapping("/remove")
    public Result<String> removeCollection(@RequestParam Long couId) {
        return Result.success(collectionService.removeCollection(couId));
    }

    /** 获取学生的收藏列表 */
    @GetMapping("/list/{stuId}")
    public Result<List<CourseCollectionVO>> getCollections(@PathVariable Long stuId) {
        return Result.success(collectionService.getCollections(stuId));
    }

    /** 检查收藏状态 */
    @GetMapping("/check")
    public Result<Boolean> checkCollectionStatus(@RequestParam Long couId) {
        return Result.success(collectionService.checkForCurrentStudent(couId));
    }

    /** 获取课程收藏数量 */
    @GetMapping("/count/{couId}")
    public Result<Integer> getCollectionCount(@PathVariable Long couId) {
        return Result.success(collectionService.getCollectionCountByCouId(couId));
    }
}
