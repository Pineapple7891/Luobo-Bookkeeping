package com.example.aibook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aibook.common.BusinessException;
import com.example.aibook.common.ErrorCode;
import com.example.aibook.mapper.AppUserMapper;
import com.example.aibook.model.entity.AppUser;
import com.example.aibook.model.vo.AuthUserVO;
import com.example.aibook.security.PasswordUtil;
import com.example.aibook.service.AuthService;
import com.example.aibook.service.UserSeedService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final AppUserMapper userMapper;
    private final UserSeedService userSeedService;

    public AuthServiceImpl(AppUserMapper userMapper, UserSeedService userSeedService) {
        this.userMapper = userMapper;
        this.userSeedService = userSeedService;
    }

    @Override
    public AuthUserVO login(String username, String password) {
        AppUser user = findByUsername(username);
        // 用户不存在与密码错误返回同一提示，避免暴露账号是否存在。
        if (user == null || !PasswordUtil.matches(password, user.getSalt(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }
        return toVO(user);
    }

    @Override
    @Transactional
    public AuthUserVO register(String username, String password) {
        String normalized = normalizeUsername(username);
        if (findByUsername(normalized) != null) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS);
        }

        long now = System.currentTimeMillis();
        String salt = PasswordUtil.generateSalt();
        AppUser user = new AppUser();
        user.setUsername(normalized);
        user.setSalt(salt);
        user.setPasswordHash(PasswordUtil.hash(password, salt));
        user.setDefaultCurrency("CNY");
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            // 并发注册同名账号时由唯一索引兜底。
            throw new BusinessException(ErrorCode.USERNAME_EXISTS);
        }

        userSeedService.seedDefaults(user.getId());
        return toVO(user);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        AppUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        if (!PasswordUtil.matches(oldPassword, user.getSalt(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.PASSWORD_MISMATCH);
        }

        String salt = PasswordUtil.generateSalt();
        user.setSalt(salt);
        user.setPasswordHash(PasswordUtil.hash(newPassword, salt));
        user.setUpdatedAt(System.currentTimeMillis());
        userMapper.updateById(user);
    }

    @Override
    public AuthUserVO findById(Long userId) {
        if (userId == null) {
            return null;
        }
        AppUser user = userMapper.selectById(userId);
        return user == null ? null : toVO(user);
    }

    private AppUser findByUsername(String username) {
        return userMapper.selectOne(new LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getUsername, normalizeUsername(username)));
    }

    private String normalizeUsername(String username) {
        return username == null ? "" : username.trim();
    }

    private AuthUserVO toVO(AppUser user) {
        return new AuthUserVO(user.getId(), user.getUsername());
    }
}