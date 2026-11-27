package com.company.training.modules.auth.service;

import com.company.training.modules.auth.dto.LoginRequest;
import com.company.training.modules.auth.dto.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest loginRequest);
    LoginResponse studentLogin(LoginRequest loginRequest);
}