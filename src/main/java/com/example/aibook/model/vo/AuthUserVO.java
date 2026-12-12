package com.example.aibook.model.vo;

/**
 * 登录态返回的用户信息，不包含密码哈希与盐。
 */
public class AuthUserVO {

    private Long id;
    private String username;

    public AuthUserVO() {
    }

    public AuthUserVO(Long id, String username) {
        this.id = id;
        this.username = username;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}