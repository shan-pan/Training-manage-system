package com.company.training.modules.practice.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.practice.entity.StudentPractice;
import com.company.training.modules.practice.service.StudentPracticeService;
import com.company.training.modules.practice.vo.StudentPracticeVO;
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
 * 提供学生实践报名接口。
 */
@RestController
@RequestMapping("/api/student-practice")
public class StudentPracticeController {

    @Autowired
    private StudentPracticeService studentPracticeService;

    @GetMapping("/practice/{practiceId}")
    public Result<List<StudentPracticeVO>> getStudentPracticesByPracticeId(@PathVariable Long practiceId) {
        return Result.success(studentPracticeService.getStudentPracticesByPracticeId(practiceId));
    }

    @GetMapping("/student/{studentId}")
    public Result<List<StudentPractice>> getStudentPracticesByStudentId(@PathVariable Long studentId) {
        return Result.success(studentPracticeService.getStudentPracticesByStudentId(studentId));
    }

    @PostMapping
    public Result<Boolean> saveStudentPractice(@RequestBody StudentPractice studentPractice) {
        return Result.success(studentPracticeService.saveStudentPracticeForCurrentStudent(studentPractice));
    }

    @PutMapping
    public Result<Boolean> updateStudentPractice(@RequestBody StudentPractice studentPractice) {
        return Result.success(studentPracticeService.updateStudentPracticeForCurrentStudent(studentPractice));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteStudentPractice(@PathVariable Long id) {
        return Result.success(studentPracticeService.deleteStudentPracticeForCurrentStudent(id));
    }

    @DeleteMapping("/student/{studentId}/practice/{practiceId}")
    public Result<Boolean> deleteByStudentAndPractice(@PathVariable Long studentId,
                                                      @PathVariable Long practiceId) {
        return Result.success(studentPracticeService.deleteByStudentAndPractice(studentId, practiceId));
    }

    @GetMapping("/student/{studentId}/practice/{practiceId}")
    public Result<StudentPractice> getStudentPracticeByStudentAndPractice(@PathVariable Long studentId,
                                                                          @PathVariable Long practiceId) {
        return Result.success(
                studentPracticeService.getStudentPracticeByStudentAndPractice(studentId, practiceId));
    }

    @GetMapping("/check/{studentId}/{practiceId}")
    public Result<Boolean> isStudentEnrolledInPractice(@PathVariable Long studentId,
                                                       @PathVariable Long practiceId) {
        return Result.success(studentPracticeService.isStudentEnrolledInPractice(studentId, practiceId));
    }
}
