package com.example.aibook.service;

/**
 * 为新用户写入默认账户与分类，初始注册与演示用户初始化共用。
 */
public interface UserSeedService {

    void seedDefaults(long userId);
}