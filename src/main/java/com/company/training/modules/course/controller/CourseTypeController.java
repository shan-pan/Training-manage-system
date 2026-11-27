package com.company.training.modules.course.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.course.entity.CourseType;
import com.company.training.common.web.Result;
import com.company.training.modules.course.service.CourseTypeService;
import com.company.training.common.security.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 提供课程分类接口
 */
@Slf4j
@RestController
@RequestMapping("/api/course-type")
public class CourseTypeController {

    @Autowired
    private CourseTypeService courseTypeService;

    @Autowired
    private AuthUtil authUtil;

    @PostMapping
    public Result<CourseType> createType(@RequestBody CourseType courseType,
                                         HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(courseTypeService.createType(courseType));
    }

    @PutMapping("/{id}")
    public Result<Boolean> updateType(@PathVariable Long id,
                                      @RequestBody CourseType courseType,
                                      HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(courseTypeService.updateType(id, courseType));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteType(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(courseTypeService.deleteType(id));
    }

    /**
     * 获取所有课程类型（树形结构）
     */
    @GetMapping("/tree")
    public Result<List<CourseType>> getCourseTypeTree() {
        List<CourseType> typeTree = courseTypeService.getCourseTypeTree();
        return Result.success(typeTree);
    }

    /**
     * 根据父类型ID获取子类型列表
     */
    @GetMapping("/children/{parentId}")
    public Result<List<CourseType>> getChildrenByParentId(@PathVariable Long parentId) {
        List<CourseType> children = courseTypeService.getChildrenByParentId(parentId);
        return Result.success(children);
    }

    /**
     * 根据ID获取类型详情
     */
    @GetMapping("/{id}")
    public Result<CourseType> getTypeById(@PathVariable Long id) {
        CourseType courseType = courseTypeService.getTypeById(id);
        return Result.success(courseType);
    }
}
