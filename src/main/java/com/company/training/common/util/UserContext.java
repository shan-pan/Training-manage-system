package com.company.training.common.util;

import com.company.training.common.filter.JwtAuthenticationFilter;
import com.company.training.common.web.BusinessException;

/**
 * 当前登录用户上下文。
 * <p>
 * 由 {@link JwtAuthenticationFilter} 在请求进入时写入、请求结束时清理，
 * 供 Controller 之下的 Service / AuthUtil 获取当前用户，不再依赖 HttpServletRequest。
 */
public final class UserContext {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();

    private UserContext() {
    }

    public static void setUserId(Long userId) {
        if (userId == null) {
            USER_ID.remove();
        } else {
            USER_ID.set(userId);
        }
    }

    /**
     * 获取当前登录用户 ID，未登录时抛 401。
     */
    public static Long getUserId() {
        Long userId = USER_ID.get();
        if (userId == null) {
            throw new BusinessException(401, "未获取到登录用户，请重新登录");
        }
        return userId;
    }

    /**
     * 获取当前登录用户 ID，未登录时返回 null（用于可选登录场景）。
     */
    public static Long getUserIdOrNull() {
        return USER_ID.get();
    }

    public static void clear() {
        USER_ID.remove();
    }
}
