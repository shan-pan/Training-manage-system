package com.company.training.modules.auth.service;

import com.company.training.modules.auth.dto.LoginRequest;
import com.company.training.modules.auth.dto.LoginResponse;
import com.company.training.modules.student.vo.StudentLoginVO;

public interface AuthService {
    LoginResponse login(LoginRequest loginRequest);
    LoginResponse studentLogin(LoginRequest loginRequest);

    /** 学生登录（异常也转换为 success=false 的结果，供学生端接口直接返回） */
    StudentLoginVO studentLoginResult(LoginRequest loginRequest);
}