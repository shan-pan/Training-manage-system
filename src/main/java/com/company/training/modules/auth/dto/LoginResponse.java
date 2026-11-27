package com.company.training.modules.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    /**
     * 登录凭证
     */
    private String token;
    /**
     * 用户信息
     */
    private UserInfo userInfo;

    /**
     * 用户信息DTO
     */
       @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        /**
         * 用户ID
         */
        private Long id;
        /**
         * 用户名
         */
        private String username;
        // private String realName; // Removed as per User entity changes
        // private String avatarUrl; // Removed as per User entity changes
        /**
         * 角色ID
         */
        private Integer role; // Renamed from roleId and matches User entity
    }
}