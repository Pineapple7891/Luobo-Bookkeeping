package com.example.aibook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aibook.client.LlmClient;
import com.example.aibook.client.LlmConfig;
import com.example.aibook.common.BusinessException;
import com.example.aibook.common.ErrorCode;
import com.example.aibook.common.TimeUtil;
import com.example.aibook.mapper.AccountMapper;
import com.example.aibook.mapper.AiParseLogMapper;
import com.example.aibook.mapper.CategoryMapper;
import com.example.aibook.model.entity.Account;
import com.example.aibook.model.entity.AiParseLog;
import com.example.aibook.model.entity.Category;
import com.example.aibook.model.vo.AiDraftVO;
import com.example.aibook.service.AiParseService;
import com.example.aibook.service.AppSettingService;
import com.example.aibook.service.RuleBasedParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AiParseServiceImpl implements AiParseService {

    private static final Logger log = LoggerFactory.getLogger(AiParseServiceImpl.class);

    private static final String SYSTEM_PROMPT = loadSystemPrompt();

    private final LlmClient llmClient;
    private final RuleBasedParser ruleBasedParser;
    private final AppSettingService appSettingService;
    private final AccountMapper accountMapper;
    private final CategoryMapper categoryMapper;
    private final AiParseLogMapper logMapper;
    private final ObjectMapper objectMapper;

    public AiParseServiceImpl(LlmClient llmClient,
                              RuleBasedParser ruleBasedParser,
                              AppSettingService appSettingService,
                              AccountMapper accountMapper,
                              CategoryMapper categoryMapper,
                              AiParseLogMapper logMapper,
                              ObjectMapper objectMapper) {
        this.llmClient = llmClient;
        this.ruleBasedParser = ruleBasedParser;
        this.appSettingService = appSettingService;
        this.accountMapper = accountMapper;
        this.categoryMapper = categoryMapper;
        this.logMapper = logMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiDraftVO parse(String text, Long userId) {
        LlmConfig config = appSettingService.resolveAiConfig(userId);
        AiDraftVO draft = null;
        String usedModel = "rule-based";

        if (!config.getApiKey().trim().isEmpty() && !config.getBaseUrl().trim().isEmpty()) {
            usedModel = config.getModel();
            try {
                String arguments = llmClient.chat(config, buildSystemPrompt(userId), text);
                draft = normalize(fromJson(arguments, text), userId);
            } catch (Exception e) {
                log.warn("AI 解析失败，尝试规则兜底: {}", e.getMessage());
                usedModel = "rule-based";
                draft = null;
            }
        }

        if (draft == null) {
            AiDraftVO ruleDraft = ruleBasedParser.parse(text);
            if (ruleDraft != null) {
                draft = normalize(ruleDraft, userId);
            }
        }

        if (draft == null || draft.getAmount() == null || draft.getAmount().signum() <= 0) {
            writeLog(userId, text, draft, usedModel, false, ErrorCode.AI_PARSE_FAILED.getMessage());
            throw new BusinessException(ErrorCode.AI_PARSE_FAILED);
        }

        writeLog(userId, text, draft, usedModel, true, null);
        return draft;
    }

    private AiDraftVO fromJson(String arguments, String rawText) throws Exception {
        JsonNode node = objectMapper.readTree(arguments);
        if (node.isTextual()) {
            node = objectMapper.readTree(node.asText());
        }

        String type = text(node, "type", "expense");
        BigDecimal amount = BigDecimal.ZERO;
        if (node.hasNonNull("amount")) {
            try {
                amount = new BigDecimal(node.get("amount").asText());
            } catch (NumberFormatException ignored) {
                amount = BigDecimal.ZERO;
            }
        }

        double confidence = node.hasNonNull("confidence") ? node.get("confidence").asDouble() : 0.5;

        return new AiDraftVO(
                type,
                amount,
                text(node, "category", null),
                text(node, "account", null),
                text(node, "occurredAt", null),
                text(node, "note", null),
                confidence,
                rawText);
    }

    private AiDraftVO normalize(AiDraftVO draft, Long userId) {
        String type = "income".equals(draft.getType()) ? "income" : "expense";

        BigDecimal amount = draft.getAmount() == null ? BigDecimal.ZERO : draft.getAmount();
        amount = amount.setScale(2, RoundingMode.HALF_UP);

        String occurredAt = draft.getOccurredAt();
        try {
            occurredAt = TimeUtil.format(TimeUtil.toEpochMillis(occurredAt));
        } catch (RuntimeException e) {
            occurredAt = TimeUtil.format(System.currentTimeMillis());
        }

        String account = resolveAccount(draft.getAccount(), userId);
        String category = resolveCategory(draft.getCategory(), type, userId);

        String note = draft.getNote() == null ? null : draft.getNote().trim();
        if (note != null && note.length() > 100) {
            note = note.substring(0, 100);
        }

        double confidence = Math.max(0, Math.min(1, draft.getConfidence()));

        return new AiDraftVO(type, amount, category, account, occurredAt, note, confidence,
                draft.getRawText());
    }

    private String resolveAccount(String requested, Long userId) {
        List<Account> accounts = accountMapper.selectList(new LambdaQueryWrapper<Account>()
                .eq(Account::getUserId, userId)
                .orderByDesc(Account::getIsDefault)
                .orderByAsc(Account::getId));
        if (accounts.isEmpty()) {
            return "现金";
        }
        if (requested != null && !requested.trim().isEmpty()) {
            String name = requested.trim();
            for (Account account : accounts) {
                if (account.getName().equals(name)) {
                    return name;
                }
            }
        }
        return accounts.get(0).getName();
    }

    private String resolveCategory(String requested, String type, Long userId) {
        List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                        .eq(Category::getUserId, userId)
                        .eq(Category::getType, type)
                        .orderByAsc(Category::getSortOrder)
                        .orderByAsc(Category::getId))
                .stream()
                .filter(category -> type.equals(category.getType()))
                .collect(Collectors.toList());
        if (categories.isEmpty()) {
            return null;
        }
        if (requested != null && !requested.trim().isEmpty()) {
            String name = requested.trim();
            for (Category category : categories) {
                if (category.getName().equals(name)) {
                    return name;
                }
            }
        }
        String fallbackName = "income".equals(type) ? "其他收入" : "其他支出";
        for (Category category : categories) {
            if (category.getName().equals(fallbackName)) {
                return fallbackName;
            }
        }
        return categories.get(0).getName();
    }

    private String buildSystemPrompt(Long userId) {
        List<Account> accounts = accountMapper.selectList(new LambdaQueryWrapper<Account>()
                .eq(Account::getUserId, userId)
                .orderByDesc(Account::getIsDefault)
                .orderByAsc(Account::getId));
        List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, userId)
                .orderByAsc(Category::getSortOrder)
                .orderByAsc(Category::getId));

        String accountNames = joinNames(accounts.stream()
                .map(Account::getName)
                .collect(Collectors.toList()), "现金");
        String expenseNames = joinNames(categories.stream()
                .filter(category -> "expense".equals(category.getType()))
                .map(Category::getName)
                .collect(Collectors.toList()), "其他支出");
        String incomeNames = joinNames(categories.stream()
                .filter(category -> "income".equals(category.getType()))
                .map(Category::getName)
                .collect(Collectors.toList()), "其他收入");

        return SYSTEM_PROMPT
                + "\n\n【当前用户可用账户】" + accountNames + "。"
                + "\n【当前用户可用支出分类】" + expenseNames + "。"
                + "\n【当前用户可用收入分类】" + incomeNames + "。"
                + "\ncategory 和 account 必须从以上列表中选择，不要编造列表外的名称。"
                + "\n当前时间：" + TimeUtil.format(System.currentTimeMillis()) + "（Asia/Shanghai）。";
    }

    private String joinNames(List<String> names, String fallback) {
        if (names == null || names.isEmpty()) {
            return fallback;
        }
        return String.join("、", names);
    }

    private String text(JsonNode node, String field, String defaultValue) {
        return node.hasNonNull(field) && !node.get(field).asText().trim().isEmpty()
                ? node.get(field).asText().trim()
                : defaultValue;
    }

    private void writeLog(Long userId, String rawText, AiDraftVO draft, String model,
                          boolean success, String errorMessage) {
        try {
            AiParseLog entry = new AiParseLog();
            entry.setUserId(userId);
            entry.setRawText(rawText);
            entry.setParsedJson(draft == null ? null : objectMapper.writeValueAsString(draft));
            entry.setModel(model);
            entry.setSuccess(success ? 1 : 0);
            entry.setErrorMessage(errorMessage);
            entry.setCreatedAt(System.currentTimeMillis());
            logMapper.insert(entry);
        } catch (Exception e) {
            log.warn("写入 AI 解析日志失败: {}", e.getMessage());
        }
    }

    private static String loadSystemPrompt() {
        try (InputStream input = AiParseServiceImpl.class.getResourceAsStream("/prompts/system-prompt.txt")) {
            if (input == null) {
                throw new IllegalStateException("缺少 prompts/system-prompt.txt");
            }
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int length;
            while ((length = input.read(buffer)) != -1) {
                output.write(buffer, 0, length);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("读取系统提示词失败", e);
        }
    }
}