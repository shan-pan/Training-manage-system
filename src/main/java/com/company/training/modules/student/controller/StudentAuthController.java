package com.company.training.modules.student.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.auth.dto.LoginRequest;
import com.company.training.modules.auth.service.AuthService;
import com.company.training.modules.student.service.StudentService;
import com.company.training.modules.student.vo.StudentLoginVO;
import com.company.training.modules.student.vo.StudentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 提供学生登录/个人信息接口。
 */
@RestController
@RequestMapping("/api/student")
public class StudentAuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private StudentService studentService;

    @PostMapping("/login")
    public ResponseEntity<StudentLoginVO> login(@RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(authService.studentLoginResult(loginRequest));
    }

    @GetMapping("/profile")
    public Result<StudentVO> getStudentProfile() {
        return Result.success(studentService.getStudentProfileForCurrentUser());
    }
}
