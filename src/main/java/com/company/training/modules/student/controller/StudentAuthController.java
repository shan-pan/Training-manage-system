package com.company.training.modules.student.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.web.Result;
import com.company.training.modules.student.vo.StudentVO;
import com.company.training.modules.auth.dto.LoginRequest;
import com.company.training.modules.auth.dto.LoginResponse;
import com.company.training.modules.auth.service.AuthService;
import com.company.training.modules.student.service.StudentService;
import com.company.training.common.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 提供学生登录/个人信息接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/student")
public class StudentAuthController {

    @Autowired
    private AuthService authService;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest loginRequest) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            LoginResponse loginResponse = authService.studentLogin(loginRequest);
            
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("token", loginResponse.getToken());
            response.put("user", loginResponse.getUserInfo());
            
        } catch (RuntimeException e) {
            log.warn("请求处理异常: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public Result<StudentVO> getStudentProfile(HttpServletRequest request) {
        Long userId = jwtUtil.parseUserId(request.getHeader("Authorization"));
        return Result.success(studentService.getStudentProfile(userId));
    }
}
