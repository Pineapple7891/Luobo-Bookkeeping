package com.example.aibook.controller;

import com.example.aibook.common.Result;
import com.example.aibook.model.dto.ChangePasswordRequest;
import com.example.aibook.model.dto.LoginRequest;
import com.example.aibook.model.dto.RegisterRequest;
import com.example.aibook.model.vo.AuthUserVO;
import com.example.aibook.security.AuthContext;
import com.example.aibook.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<AuthUserVO> login(@Valid @RequestBody LoginRequest request,
                                    HttpServletRequest httpRequest) {
        AuthUserVO user = authService.login(request.getUsername(), request.getPassword());
        bindSession(httpRequest, user.getId());
        return Result.ok(user);
    }

    @PostMapping("/register")
    public Result<AuthUserVO> register(@Valid @RequestBody RegisterRequest request,
                                       HttpServletRequest httpRequest) {
        AuthUserVO user = authService.register(request.getUsername(), request.getPassword());
        bindSession(httpRequest, user.getId());
        return Result.ok(user);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return Result.ok(null);
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(AuthContext.currentUserId(),
                request.getOldPassword(), request.getNewPassword());
        return Result.ok(null);
    }

    @GetMapping("/me")
    public Result<AuthUserVO> me(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        Object userId = session == null ? null : session.getAttribute(AuthContext.USER_ID_KEY);
        if (userId == null) {
            return Result.ok(null);
        }
        return Result.ok(authService.findById((Long) userId));
    }

    /**
     * 登录成功后重建会话，防止会话固定攻击。
     */
    private void bindSession(HttpServletRequest request, Long userId) {
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(AuthContext.USER_ID_KEY, userId);
    }
}