package com.example.aibook.client;

import com.example.aibook.client.dto.ChatCompletionRequest;
import com.example.aibook.client.dto.ChatCompletionResponse;
import com.example.aibook.client.dto.ToolCall;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * OpenAI 兼容 Chat Completions 客户端，强制使用 record_transaction 工具。
 * Java 8 版本使用 RestTemplate。
 */
@Component
public class LlmClient {

    public static final String TOOL_NAME = "record_transaction";

    public String chat(LlmConfig config, String systemPrompt, String userText) {
        if (config.getApiKey().trim().isEmpty()) {
            throw new IllegalStateException("AI API Key 未配置");
        }

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(config.getTimeoutMs());
        requestFactory.setReadTimeout(config.getTimeoutMs());

        RestTemplate restTemplate = new RestTemplate(requestFactory);

        ChatCompletionRequest request = new ChatCompletionRequest(
                config.getModel(),
                Arrays.asList(
                        new ChatCompletionRequest.Message("system", systemPrompt),
                        new ChatCompletionRequest.Message("user", userText)),
                Arrays.asList(new ChatCompletionRequest.Tool("function",
                        new ChatCompletionRequest.Function(
                                TOOL_NAME, "记录一笔账目", toolParameters()))),
                new ChatCompletionRequest.ToolChoice("function",
                        new ChatCompletionRequest.FunctionRef(TOOL_NAME)),
                config.getTemperature());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(config.getApiKey());

        HttpEntity<ChatCompletionRequest> entity = new HttpEntity<>(request, headers);

        ChatCompletionResponse response;
        try {
            ResponseEntity<ChatCompletionResponse> responseEntity = restTemplate.postForEntity(
                    config.getBaseUrl() + "/chat/completions",
                    entity,
                    ChatCompletionResponse.class);
            response = responseEntity.getBody();
        } catch (HttpStatusCodeException e) {
            throw new IllegalStateException(
                    "LLM 调用失败: HTTP " + e.getRawStatusCode() + " " + e.getResponseBodyAsString(), e);
        } catch (RestClientException e) {
            throw new IllegalStateException("LLM 调用失败: " + e.getMessage(), e);
        }

        if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
            throw new IllegalStateException("LLM 返回为空");
        }

        ChatCompletionResponse.Message message = response.getChoices().get(0).getMessage();
        if (message == null) {
            throw new IllegalStateException("LLM 返回缺少 message");
        }

        if (message.getToolCalls() != null && !message.getToolCalls().isEmpty()) {
            ToolCall.FunctionCall function = message.getToolCalls().get(0).getFunction();
            if (function != null && function.getArguments() != null
                    && !function.getArguments().trim().isEmpty()) {
                return stripCodeFence(function.getArguments());
            }
        }

        if (message.getContent() != null && !message.getContent().trim().isEmpty()) {
            return stripCodeFence(message.getContent());
        }

        throw new IllegalStateException("LLM 未返回工具调用或内容");
    }

    private String stripCodeFence(String value) {
        String text = value.trim();
        if (text.startsWith("```")) {
            int firstNewline = text.indexOf('\n');
            if (firstNewline > 0) {
                text = text.substring(firstNewline + 1);
            }
            if (text.endsWith("```")) {
                text = text.substring(0, text.length() - 3);
            }
        }
        return text.trim();
    }

    private Map<String, Object> toolParameters() {
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("type", map("type", "string", "enum", Arrays.asList("expense", "income")));
        properties.put("amount", map("type", "number", "description", "金额，单位元，正数"));
        properties.put("category", map("type", "string"));
        properties.put("account", map("type", "string"));
        properties.put("occurredAt", map("type", "string", "description", "yyyy-MM-dd HH:mm"));
        properties.put("note", map("type", "string"));
        properties.put("confidence", map("type", "number"));

        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        schema.put("properties", properties);
        schema.put("required", Arrays.asList("type", "amount"));
        return schema;
    }

    private static Map<String, Object> map(Object... keyValues) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            result.put((String) keyValues[i], keyValues[i + 1]);
        }
        return result;
    }
}