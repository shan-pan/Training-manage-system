package com.company.training.modules.course.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.course.entity.CourseType;
import com.company.training.modules.course.service.CourseTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供课程分类接口
 */
@RestController
@RequestMapping("/api/course-type")
public class CourseTypeController {

    @Autowired
    private CourseTypeService courseTypeService;

    @PostMapping
    public Result<CourseType> createType(@RequestBody CourseType courseType) {
        return Result.success(courseTypeService.createType(courseType));
    }

    @PutMapping("/{id}")
    public Result<Boolean> updateType(@PathVariable Long id,
                                      @RequestBody CourseType courseType) {
        return Result.success(courseTypeService.updateType(id, courseType));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteType(@PathVariable Long id) {
        return Result.success(courseTypeService.deleteType(id));
    }

    /** 获取所有课程类型（树形结构） */
    @GetMapping("/tree")
    public Result<List<CourseType>> getCourseTypeTree() {
        return Result.success(courseTypeService.getCourseTypeTree());
    }

    /** 根据父类型ID获取子类型列表 */
    @GetMapping("/children/{parentId}")
    public Result<List<CourseType>> getChildrenByParentId(@PathVariable Long parentId) {
        return Result.success(courseTypeService.getChildrenByParentId(parentId));
    }

    /** 根据ID获取类型详情 */
    @GetMapping("/{id}")
    public Result<CourseType> getTypeById(@PathVariable Long id) {
        return Result.success(courseTypeService.getTypeById(id));
    }
}
