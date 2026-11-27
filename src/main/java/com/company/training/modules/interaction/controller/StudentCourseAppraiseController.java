package com.company.training.modules.interaction.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.interaction.entity.StudentCourseAppraise;
import com.company.training.modules.interaction.vo.AppraiseVO;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.interaction.service.StudentCourseAppraiseService;
import com.company.training.common.security.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 提供学生课程评价接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/student-course-appraise")
public class StudentCourseAppraiseController {

    @Autowired
    private StudentCourseAppraiseService studentCourseAppraiseService;

    @Autowired
    private AuthUtil authUtil;

    // 获取课程的所有评价
    @GetMapping("/course/{couId}")
    public Result<List<AppraiseVO>> getAppraisesByCourseId(@PathVariable Long couId) {
        return Result.success(studentCourseAppraiseService.getAppraiseVOsByCourseId(couId));
    }

    // 获取课程评价统计信息（平均分、总数、评价列表）
    @GetMapping("/course/{couId}/statistics")
    public Result<Map<String, Object>> getCourseAppraiseStatistics(@PathVariable Long couId) {
        Map<String, Object> statistics = studentCourseAppraiseService.getCourseAppraiseStatistics(couId);
        return Result.success(statistics);
    }

    // 获取学生对特定课程的评价
    @GetMapping("/student-course")
    public Result<StudentCourseAppraise> getAppraiseByStudentAndCourse(
            @RequestParam Long couId, HttpServletRequest request) {
        Long stuId = authUtil.currentStudentId(request);
        try {
            StudentCourseAppraise appraise =
                    studentCourseAppraiseService.getAppraiseByStudentAndCourse(stuId, couId);
            return Result.success(appraise);
        } catch (Exception e) {
            log.warn("获取评价失败: {}", e.getMessage(), e);
            return Result.error("获取评价失败：" + e.getMessage());
        }
    }

    // 学生提交课程评价
    @PostMapping("/submit")
    public Result<String> submitAppraise(@RequestBody StudentCourseAppraise appraise, HttpServletRequest request) {
        Long stuId = authUtil.currentStudentId(request);
        authUtil.requireCourseAccess(request, stuId, appraise.getCouId());
        try {
            appraise.setStuId(stuId);

            // 检查是否已经评价过
            StudentCourseAppraise existingAppraise = studentCourseAppraiseService.getAppraiseByStudentAndCourse(
                    stuId, appraise.getCouId());

            boolean success;
            if (existingAppraise != null) {
                // 更新现有评价
                appraise.setId(existingAppraise.getId());
                success = studentCourseAppraiseService.updateAppraise(appraise);
            } else {
                // 创建新评价
                success = studentCourseAppraiseService.saveAppraise(appraise);
            }

            if (success) {
                return Result.success("评价提交成功");
            } else {
                return Result.error("评价提交失败");
            }
        } catch (Exception e) {
            log.warn("评价提交失败: {}", e.getMessage(), e);
            return Result.error("评价提交失败：" + e.getMessage());
        }
    }

    // 获取学生的所有评价
    @GetMapping("/my-appraises")
    public Result<List<AppraiseVO>> getMyAppraises(HttpServletRequest request) {
        Long stuId = authUtil.currentStudentId(request);
        return Result.success(studentCourseAppraiseService.getAppraiseVOsByStudentId(stuId));
    }

    // 删除评价
    @DeleteMapping("/{id}")
    public Result<String> deleteAppraise(@PathVariable Long id, HttpServletRequest request) {
        Long stuId = authUtil.currentStudentId(request);
        StudentCourseAppraise appraise = studentCourseAppraiseService.getAppraiseById(id);
        if (appraise == null) {
            throw new BusinessException(404, "评价不存在");
        }
        if (!appraise.getStuId().equals(stuId)) {
            throw new BusinessException(403, "无权删除此评价");
        }
        try {
            boolean success = studentCourseAppraiseService.deleteAppraise(id);
            if (success) {
                return Result.success("评价删除成功");
            } else {
                return Result.error("评价删除失败");
            }
        } catch (Exception e) {
            log.warn("评价删除失败: {}", e.getMessage(), e);
            return Result.error("评价删除失败：" + e.getMessage());
        }
    }
}
