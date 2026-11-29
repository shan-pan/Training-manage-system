package com.company.training.modules.student.vo;

import com.company.training.modules.auth.dto.LoginResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 学生登录返回结果。
 * <p>
 * 保持原有 { success, message, token, user } 结构，不额外套 Result。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StudentLoginVO {

    private Boolean success;

    private String message;

    private String token;

    private LoginResponse.UserInfo user;
}
