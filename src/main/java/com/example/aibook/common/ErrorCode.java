package com.example.aibook.common;

public enum ErrorCode {

    SUCCESS(0, "ok"),
    PARAM_ERROR(40001, "参数错误"),
    UNAUTHORIZED(40101, "未登录"),
    LOGIN_FAILED(40102, "用户名或密码错误"),
    PASSWORD_MISMATCH(40103, "原密码不正确"),
    NOT_FOUND(40401, "资源不存在"),
    USERNAME_EXISTS(40901, "用户名已存在"),
    INTERNAL_ERROR(50000, "系统错误"),
    AI_CALL_FAILED(50001, "AI 服务调用失败"),
    AI_PARSE_FAILED(50002, "无法识别这笔账");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}