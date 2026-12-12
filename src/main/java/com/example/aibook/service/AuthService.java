package com.example.aibook.service;

import com.example.aibook.model.vo.AuthUserVO;

public interface AuthService {

    AuthUserVO login(String username, String password);

    AuthUserVO register(String username, String password);

    void changePassword(Long userId, String oldPassword, String newPassword);

    AuthUserVO findById(Long userId);
}