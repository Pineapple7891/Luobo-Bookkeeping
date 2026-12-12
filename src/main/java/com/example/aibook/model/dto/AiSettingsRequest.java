package com.example.aibook.model.dto;

import javax.validation.constraints.Size;

public class AiSettingsRequest {

    @Size(max = 300, message = "Base URL 过长")
    private String baseUrl;

    @Size(max = 300, message = "API Key 过长")
    private String apiKey;

    @Size(max = 100, message = "模型名称过长")
    private String model;

    public AiSettingsRequest() {
    }

    public AiSettingsRequest(String baseUrl, String apiKey, String model) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.model = model;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}