package com.example.aibook.client;

/**
 * 一次 LLM 调用使用的有效配置（数据库设置优先于环境配置）。
 */
public class LlmConfig {

    private final String baseUrl;
    private final String apiKey;
    private final String model;
    private final int timeoutMs;
    private final double temperature;

    public LlmConfig(String baseUrl, String apiKey, String model, int timeoutMs, double temperature) {
        String normalizedBaseUrl = baseUrl == null ? "" : baseUrl.trim();
        while (normalizedBaseUrl.endsWith("/")) {
            normalizedBaseUrl = normalizedBaseUrl.substring(0, normalizedBaseUrl.length() - 1);
        }
        this.baseUrl = normalizedBaseUrl;
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = model == null ? "" : model.trim();
        this.timeoutMs = timeoutMs <= 0 ? 10000 : timeoutMs;
        this.temperature = temperature;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getModel() {
        return model;
    }

    public int getTimeoutMs() {
        return timeoutMs;
    }

    public double getTemperature() {
        return temperature;
    }
}