package com.company.training.modules.practice.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.practice.entity.Practice;
import com.company.training.modules.practice.service.PracticeService;
import com.company.training.modules.practice.vo.PracticeVO;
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
 * 提供实践活动接口。
 */
@RestController
@RequestMapping("/api/practice")
public class PracticeController {

    @Autowired
    private PracticeService practiceService;

    @GetMapping("/list/{courseId}")
    public Result<List<Practice>> getPracticeList(@PathVariable Long courseId) {
        return Result.success(practiceService.getPracticeList(courseId));
    }

    @GetMapping("/course/{courseId}")
    public Result<Course> getCourseInfo(@PathVariable Long courseId) {
        return Result.success(practiceService.getCourseInfo(courseId));
    }

    @PostMapping
    public Result<Boolean> savePractice(@RequestBody Practice practice) {
        return Result.success(practiceService.savePractice(practice));
    }

    @PutMapping
    public Result<Boolean> updatePractice(@RequestBody Practice practice) {
        return Result.success(practiceService.updatePractice(practice));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deletePractice(@PathVariable Long id) {
        return Result.success(practiceService.deletePractice(id));
    }

    @PostMapping("/batch")
    public Result<Boolean> batchSavePractices(@RequestBody List<Practice> practices) {
        return Result.success(practiceService.batchSavePractices(practices));
    }

    @GetMapping("/all")
    public Result<List<PracticeVO>> getAllPractices() {
        return Result.success(practiceService.getAllPractices());
    }

    @GetMapping("/{id}")
    public Result<Practice> getPracticeById(@PathVariable Long id) {
        return Result.success(practiceService.getPracticeById(id));
    }

    @GetMapping("/teacher/{teacherId}")
    public Result<List<PracticeVO>> getPracticesByTeacherId(@PathVariable Long teacherId) {
        return Result.success(practiceService.getPracticesByTeacherId(teacherId));
    }
}
