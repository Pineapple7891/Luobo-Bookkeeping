package com.example.aibook.security;

import com.example.aibook.common.BusinessException;
import com.example.aibook.common.ErrorCode;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/**
 * 当前登录用户上下文。AuthInterceptor 校验会话后把 userId 写入请求属性，
 * 业务 Controller 通过 {@link #currentUserId()} 读取，避免依赖固定演示用户。
 */
public final class AuthContext {

    /** 同时用作 Session 属性名与请求属性名。 */
    public static final String USER_ID_KEY = "authUserId";

    private AuthContext() {
    }

    public static Long currentUserId() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        Object userId = attributes == null
                ? null
                : attributes.getAttribute(USER_ID_KEY, RequestAttributes.SCOPE_REQUEST);
        if (userId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return (Long) userId;
    }
}