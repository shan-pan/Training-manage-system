package com.company.training.modules.practice.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.practice.entity.Practice;
import com.company.training.modules.practice.entity.StudentPractice;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import com.company.training.common.security.AuthUtil;
import com.company.training.modules.practice.vo.StudentPracticeVO;
import com.company.training.modules.practice.service.PracticeService;
import com.company.training.modules.practice.service.StudentPracticeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 提供学生实践报名接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/student-practice")
public class StudentPracticeController {

    @Autowired
    private StudentPracticeService studentPracticeService;

    @Autowired
    private AuthUtil authUtil;

    @Autowired
    private PracticeService practiceService;

    @GetMapping("/practice/{practiceId}")
    public Result<List<StudentPracticeVO>> getStudentPracticesByPracticeId(@PathVariable Long practiceId,
                                                                          HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(studentPracticeService.getStudentPracticesByPracticeId(practiceId));
    }

    @GetMapping("/student/{studentId}")
    public Result<List<StudentPractice>> getStudentPracticesByStudentId(@PathVariable Long studentId,
                                                                        HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, studentId);
        return Result.success(studentPracticeService.getStudentPracticesByStudentId(studentId));
    }

    @PostMapping
    public Result<Boolean> saveStudentPractice(@RequestBody StudentPractice studentPractice,
                                               HttpServletRequest request) {
        Long stuId = authUtil.currentStudentId(request);
        Long targetPracticeId = studentPractice.getPraId();
        if (studentPractice.getId() != null) {
            StudentPractice existing = studentPracticeService.getStudentPracticeById(studentPractice.getId());
            if (existing == null) {
                throw new BusinessException(404, "报名记录不存在");
            }
            if (!stuId.equals(existing.getStuId())) {
                throw new BusinessException(403, "只能操作自己的报名");
            }
            if (targetPracticeId == null) {
                targetPracticeId = existing.getPraId();
            }
        }
        if (targetPracticeId == null) {
            throw new BusinessException(400, "实践ID不能为空");
        }
        Practice practice = practiceService.getPracticeById(targetPracticeId);
        if (practice == null) {
            throw new BusinessException(404, "实践不存在");
        }
        authUtil.requireCourseAccess(request, stuId, practice.getCouId());
        studentPractice.setPraId(targetPracticeId);
        studentPractice.setStuId(stuId);
        boolean success = studentPracticeService.saveStudentPractice(studentPractice);
        return success ? Result.success(true) : Result.error("保存失败");
    }

    @PutMapping
    public Result<Boolean> updateStudentPractice(@RequestBody StudentPractice studentPractice,
                                                 HttpServletRequest request) {
        Long stuId = authUtil.currentStudentId(request);
        StudentPractice existing = studentPracticeService.getStudentPracticeById(studentPractice.getId());
        if (existing == null) {
            throw new BusinessException(404, "报名记录不存在");
        }
        if (!stuId.equals(existing.getStuId())) {
            throw new BusinessException(403, "只能操作自己的报名");
        }
        Long targetPracticeId = studentPractice.getPraId() != null
                ? studentPractice.getPraId() : existing.getPraId();
        Practice practice = practiceService.getPracticeById(targetPracticeId);
        if (practice == null) {
            throw new BusinessException(404, "实践不存在");
        }
        authUtil.requireCourseAccess(request, stuId, practice.getCouId());
        studentPractice.setPraId(targetPracticeId);
        studentPractice.setStuId(stuId);
        boolean success = studentPracticeService.updateStudentPractice(studentPractice);
        return success ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteStudentPractice(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireStudent(request);
        StudentPractice existing = studentPracticeService.getStudentPracticeById(id);
        if (existing == null) {
            throw new BusinessException(404, "报名记录不存在");
        }
        Long stuId = authUtil.currentStudentId(request);
        if (!stuId.equals(existing.getStuId())) {
            throw new BusinessException(403, "只能操作自己的报名");
        }
        boolean success = studentPracticeService.deleteStudentPractice(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }

    @DeleteMapping("/student/{studentId}/practice/{practiceId}")
    public Result<Boolean> deleteByStudentAndPractice(@PathVariable Long studentId, @PathVariable Long practiceId,
                                                      HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, studentId);
        boolean success = studentPracticeService.deleteByStudentAndPractice(studentId, practiceId);
        return success ? Result.success(true) : Result.error("删除失败");
    }

    @GetMapping("/student/{studentId}/practice/{practiceId}")
    public Result<StudentPractice> getStudentPracticeByStudentAndPractice(@PathVariable Long studentId,
                                                                          @PathVariable Long practiceId,
                                                                          HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, studentId);
        StudentPractice studentPractice = studentPracticeService.getStudentPracticeByStudentAndPractice(studentId, practiceId);
        return studentPractice != null ? Result.success(studentPractice) : Result.error("记录不存在");
    }

    @GetMapping("/check/{studentId}/{practiceId}")
    public Result<Boolean> isStudentEnrolledInPractice(@PathVariable Long studentId, @PathVariable Long practiceId,
                                                       HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, studentId);
        return Result.success(studentPracticeService.isStudentEnrolledInPractice(studentId, practiceId));
    }
}
