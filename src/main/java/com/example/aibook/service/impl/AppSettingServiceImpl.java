package com.example.aibook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aibook.client.LlmConfig;
import com.example.aibook.config.AiProperties;
import com.example.aibook.mapper.AppSettingMapper;
import com.example.aibook.model.dto.AiSettingsRequest;
import com.example.aibook.model.entity.AppSetting;
import com.example.aibook.model.vo.AiSettingsVO;
import com.example.aibook.service.AppSettingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppSettingServiceImpl implements AppSettingService {

    private static final String AI_BASE_URL = "ai.baseUrl";
    private static final String AI_API_KEY = "ai.apiKey";
    private static final String AI_MODEL = "ai.model";

    private final AppSettingMapper settingMapper;
    private final AiProperties aiProperties;

    public AppSettingServiceImpl(AppSettingMapper settingMapper, AiProperties aiProperties) {
        this.settingMapper = settingMapper;
        this.aiProperties = aiProperties;
    }

    @Override
    public String get(Long userId, String key) {
        AppSetting setting = settingMapper.selectOne(new LambdaQueryWrapper<AppSetting>()
                .eq(AppSetting::getUserId, userId)
                .eq(AppSetting::getKey, key));
        return setting == null ? null : setting.getValue();
    }

    @Override
    @Transactional
    public void put(Long userId, String key, String value) {
        AppSetting setting = settingMapper.selectOne(new LambdaQueryWrapper<AppSetting>()
                .eq(AppSetting::getUserId, userId)
                .eq(AppSetting::getKey, key));
        if (setting == null) {
            setting = new AppSetting();
            setting.setUserId(userId);
            setting.setKey(key);
            setting.setValue(value);
            settingMapper.insert(setting);
        } else {
            setting.setValue(value);
            settingMapper.updateById(setting);
        }
    }

    @Override
    public LlmConfig resolveAiConfig(Long userId) {
        String baseUrl = firstNonBlank(get(userId, AI_BASE_URL), aiProperties.getBaseUrl());
        String apiKey = firstNonBlank(get(userId, AI_API_KEY), aiProperties.getApiKey());
        String model = firstNonBlank(get(userId, AI_MODEL), aiProperties.getModel());
        return new LlmConfig(baseUrl, apiKey, model, aiProperties.getTimeoutMs(), aiProperties.getTemperature());
    }

    @Override
    public AiSettingsVO getAiSettings(Long userId) {
        LlmConfig config = resolveAiConfig(userId);
        return new AiSettingsVO(config.getBaseUrl(), mask(config.getApiKey()), config.getModel());
    }

    @Override
    @Transactional
    public void updateAiSettings(Long userId, AiSettingsRequest request) {
        if (request.getBaseUrl() != null && !request.getBaseUrl().trim().isEmpty()) {
            put(userId, AI_BASE_URL, request.getBaseUrl().trim());
        }
        if (request.getApiKey() != null && !request.getApiKey().trim().isEmpty()) {
            put(userId, AI_API_KEY, request.getApiKey().trim());
        }
        if (request.getModel() != null && !request.getModel().trim().isEmpty()) {
            put(userId, AI_MODEL, request.getModel().trim());
        }
    }

    private String firstNonBlank(String first, String fallback) {
        return first != null && !first.trim().isEmpty() ? first : fallback;
    }

    private String mask(String apiKey) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return "";
        }
        if (apiKey.length() <= 4) {
            return "****";
        }
        return "****" + apiKey.substring(apiKey.length() - 4);
    }
}