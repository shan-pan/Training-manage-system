package com.company.training.modules.auth.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.auth.entity.User;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.auth.mapper.UserMapper;
import com.company.training.modules.auth.dto.LoginRequest;
import com.company.training.modules.auth.dto.LoginResponse;
import com.company.training.modules.auth.service.AuthService;
import com.company.training.modules.student.vo.StudentLoginVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.company.training.common.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;
import java.util.function.Consumer;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private StudentMapper studentMapper;

    /**
     * 登录通用方法
     * @param loginRequest 登录请求
     * @param role 角色
     * @param portName 端口名称
     * @param extraCheck 额外检查(是否需要检查学生信息)
     * @return 登录响应
     */
    public LoginResponse doLogin(LoginRequest loginRequest,
                                 Integer role,
                                 String portName,
                                 Consumer<User> extraCheck) {
        User user = userMapper.findByUsername(loginRequest.getUsername());
        if (user == null) {
            log.warn("登录失败: username={}, reason=用户不存在", loginRequest.getUsername());
            throw new RuntimeException("用户不存在");
        }
        try {
            verifyPassword(user, loginRequest.getPassword());
        } catch (RuntimeException e) {
            log.warn("登录失败: username={}, reason={}", loginRequest.getUsername(), e.getMessage());
            throw e;
        }
        // 只允许指定角色登录 (role = role)
        if (!Objects.equals(user.getRole(), role)) {
            log.warn("登录失败: username={}, reason=角色不匹配(实际role={}, 需要role={})",
                    loginRequest.getUsername(), user.getRole(), role);
            throw new RuntimeException("无权限访问" + portName + "端");
        }
        if (extraCheck != null) {
            try {
                extraCheck.accept(user);
            } catch (RuntimeException e) {
                log.warn("登录失败: username={}, reason={}", loginRequest.getUsername(), e.getMessage());
                throw e;
            }
        }
        // 更新登录信息
        userMapper.updateUserLoginInfo(user);
        String token = jwtUtil.generateToken(user.getId());
        log.info("登录成功: username={}, role={}, userId={}",
                user.getUsername(), user.getRole(), user.getId());
        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo(
                user.getId(),
                user.getUsername(),
                user.getRole()
        );
        return new LoginResponse(token, userInfo);
    }

    /**
     * 教师登录
     * @param loginRequest 登录请求
     * @return 登录响应
     */
    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        return doLogin(loginRequest, 0, "教师", null);
    }

    /**
     * 学生登录
     * @param loginRequest 登录请求
     * @return 登录响应
     */
    @Override
    public LoginResponse studentLogin(LoginRequest loginRequest) {
        return doLogin(loginRequest, 1, "学生",user ->{
            Student student = studentMapper.findByUserId(user.getId());
            if (student == null) {
                throw new RuntimeException("学生不存在");
            }
        });
    }

    @Override
    public StudentLoginVO studentLoginResult(LoginRequest loginRequest) {
        StudentLoginVO result = new StudentLoginVO();
        try {
            LoginResponse loginResponse = studentLogin(loginRequest);
            result.setSuccess(true);
            result.setMessage("登录成功");
            result.setToken(loginResponse.getToken());
            result.setUser(loginResponse.getUserInfo());
        } catch (RuntimeException e) {
            log.warn("学生登录失败: {}", e.getMessage());
            result.setSuccess(false);
            result.setMessage(e.getMessage());
        }
        return result;
    }

    /**
     * 密码校验：BCrypt 哈希使用 matches；存量明文密码校验成功后自动升级为 BCrypt 哈希。
     * 新注册/改密用户始终写 BCrypt。
     */
    private void verifyPassword(User user, String rawPassword) {
        String stored = user.getPassword();
        if (rawPassword == null || rawPassword.isBlank() || stored == null || stored.isBlank()) {
            throw new RuntimeException("密码错误");
        }
        boolean ok;
        if (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$")) {
            ok = passwordEncoder.matches(rawPassword, stored);
        } else {
            ok = stored.equals(rawPassword);
            if (ok) {
                userMapper.updatePassword(user.getId(), passwordEncoder.encode(rawPassword));
            }
        }

        if (!ok) {
            throw new RuntimeException("密码错误");
        }
    }
}
