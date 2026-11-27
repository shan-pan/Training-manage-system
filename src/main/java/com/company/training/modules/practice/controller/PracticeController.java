package com.company.training.modules.practice.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.practice.entity.Practice;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.practice.vo.PracticeVO;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import com.company.training.common.security.AuthUtil;
import com.company.training.modules.practice.service.PracticeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 提供实践活动接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/practice")
public class PracticeController {

    @Autowired
    private PracticeService practiceService;

    @Autowired
    private AuthUtil authUtil;

    @GetMapping("/list/{courseId}")
    public Result<List<Practice>> getPracticeList(@PathVariable Long courseId) {
        List<Practice> practices = practiceService.getPracticeList(courseId);
        return Result.success(practices);
    }

    @GetMapping("/course/{courseId}")
    public Result<Course> getCourseInfo(@PathVariable Long courseId) {
        Course course = practiceService.getCourseInfo(courseId);
        return Result.success(course);
    }

    @PostMapping
    public Result<Boolean> savePractice(@RequestBody Practice practice, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        Long teacherId = authUtil.currentTeacherId(request);
        if (practice.getTeaId() == null) {
            practice.setTeaId(teacherId);
        } else if (!teacherId.equals(practice.getTeaId())) {
            throw new BusinessException(403, "只能创建自己的实践");
        }
        requireOwnCourse(request, practice.getCouId());
        boolean success = practiceService.savePractice(practice);
        return success ? Result.success(true) : Result.error("保存失败");
    }

    @PutMapping
    public Result<Boolean> updatePractice(@RequestBody Practice practice, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        Practice existing = practiceService.getPracticeById(practice.getId());
        if (existing == null) {
            throw new BusinessException(404, "实践不存在");
        }
        requireOwnPractice(request, existing);
        if (practice.getCouId() != null && !practice.getCouId().equals(existing.getCouId())) {
            requireOwnCourse(request, practice.getCouId());
        }
        boolean success = practiceService.updatePractice(practice);
        return success ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deletePractice(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        Practice existing = practiceService.getPracticeById(id);
        if (existing == null) {
            throw new BusinessException(404, "实践不存在");
        }
        requireOwnPractice(request, existing);
        boolean success = practiceService.deletePractice(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }

    @PostMapping("/batch")
    public Result<Boolean> batchSavePractices(@RequestBody List<Practice> practices,
                                              HttpServletRequest request) {
        authUtil.requireTeacher(request);
        if (practices == null || practices.isEmpty()) {
            throw new BusinessException(400, "实践列表不能为空");
        }
        Long courseId = practices.get(0).getCouId();
        if (courseId == null) {
            throw new BusinessException(400, "实践缺少课程ID");
        }
        Long teacherId = authUtil.currentTeacherId(request);
        for (Practice practice : practices) {
            if (!courseId.equals(practice.getCouId())) {
                throw new BusinessException(400, "同一批次的实践必须属于同一课程");
            }
            if (practice.getTeaId() != null && !teacherId.equals(practice.getTeaId())) {
                throw new BusinessException(403, "只能创建自己的实践");
            }
        }
        requireOwnCourse(request, courseId);
        boolean success = practiceService.batchSavePractices(practices);
        return success ? Result.success(true) : Result.error("批量保存失败");
    }

    private void requireOwnPractice(HttpServletRequest request, Practice practice) {
        Long teacherId = authUtil.currentTeacherId(request);
        if (practice.getTeaId() == null || !teacherId.equals(practice.getTeaId())) {
            throw new BusinessException(403, "只能操作自己的实践");
        }
    }

    private void requireOwnCourse(HttpServletRequest request, Long couId) {
        Course course = practiceService.getCourseInfo(couId);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        Long teacherId = authUtil.currentTeacherId(request);
        if (course.getTeaId() == null || !teacherId.equals(course.getTeaId())) {
            throw new BusinessException(403, "只能操作自己课程的实践");
        }
    }

    @GetMapping("/all")
    public Result<List<PracticeVO>> getAllPractices() {
        return Result.success(practiceService.getAllPractices());
    }

    @GetMapping("/{id}")
    public Result<Practice> getPracticeById(@PathVariable Long id) {
        Practice practice = practiceService.getPracticeById(id);
        return practice != null ? Result.success(practice) : Result.error("实践不存在");
    }

    @GetMapping("/teacher/{teacherId}")
    public Result<List<PracticeVO>> getPracticesByTeacherId(@PathVariable Long teacherId) {
        return Result.success(practiceService.getPracticesByTeacherId(teacherId));
    }
}
