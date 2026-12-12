package com.example.aibook.service;

import com.example.aibook.client.LlmConfig;
import com.example.aibook.model.dto.AiSettingsRequest;
import com.example.aibook.model.vo.AiSettingsVO;

public interface AppSettingService {

    String get(Long userId, String key);

    void put(Long userId, String key, String value);

    LlmConfig resolveAiConfig(Long userId);

    AiSettingsVO getAiSettings(Long userId);

    void updateAiSettings(Long userId, AiSettingsRequest request);
}