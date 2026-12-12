package com.example.aibook.service;

import com.example.aibook.client.LlmClient;
import com.example.aibook.client.LlmConfig;
import com.example.aibook.common.BusinessException;
import com.example.aibook.mapper.AccountMapper;
import com.example.aibook.mapper.AiParseLogMapper;
import com.example.aibook.mapper.CategoryMapper;
import com.example.aibook.model.entity.Account;
import com.example.aibook.model.entity.AiParseLog;
import com.example.aibook.model.entity.Category;
import com.example.aibook.model.vo.AiDraftVO;
import com.example.aibook.service.impl.AiParseServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AiParseServiceImplTest {

    private static final long USER_ID = 1L;

    @Mock
    private LlmClient llmClient;
    @Mock
    private RuleBasedParser ruleBasedParser;
    @Mock
    private AppSettingService appSettingService;
    @Mock
    private AccountMapper accountMapper;
    @Mock
    private CategoryMapper categoryMapper;
    @Mock
    private AiParseLogMapper logMapper;

    private AiParseServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AiParseServiceImpl(llmClient, ruleBasedParser, appSettingService,
                accountMapper, categoryMapper, logMapper, new ObjectMapper());

        when(appSettingService.resolveAiConfig(USER_ID)).thenReturn(config("test-key"));
        when(accountMapper.selectList(any())).thenReturn(Arrays.asList(
                account(1L, "现金", 1),
                account(2L, "微信", 0),
                account(3L, "银行卡", 0)));
        when(categoryMapper.selectList(any())).thenReturn(Arrays.asList(
                category(1L, "餐饮", "expense"),
                category(2L, "交通", "expense"),
                category(9L, "其他支出", "expense"),
                category(10L, "工资", "income"),
                category(13L, "其他收入", "income")));
    }

    @Test
    void parsesToolArgumentsAndWritesSuccessLog() {
        when(llmClient.chat(any(), anyString(), anyString())).thenReturn(
                "{\"type\":\"expense\",\"amount\":35.5,\"category\":\"餐饮\",\"account\":\"现金\","
                        + "\"occurredAt\":\"2026-12-09 12:00\",\"note\":\"午餐 美团\",\"confidence\":0.95}");

        AiDraftVO draft = service.parse("昨天午餐美团 35.5 元", USER_ID);

        assertThat(draft.getType()).isEqualTo("expense");
        assertThat(draft.getAmount()).isEqualByComparingTo("35.50");
        assertThat(draft.getCategory()).isEqualTo("餐饮");
        assertThat(draft.getAccount()).isEqualTo("现金");
        assertThat(draft.getOccurredAt()).isEqualTo("2026-12-09 12:00");
        assertThat(draft.getConfidence()).isEqualTo(0.95);
        assertThat(draft.getRawText()).isEqualTo("昨天午餐美团 35.5 元");

        ArgumentCaptor<AiParseLog> captor = ArgumentCaptor.forClass(AiParseLog.class);
        verify(logMapper).insert(captor.capture());
        assertThat(captor.getValue().getSuccess()).isEqualTo(1);
        assertThat(captor.getValue().getModel()).isEqualTo("test-model");
        assertThat(captor.getValue().getParsedJson()).isNotBlank();
    }

    @Test
    void normalizesInvalidTypeCategoryAccountDateAndConfidence() {
        when(llmClient.chat(any(), anyString(), anyString())).thenReturn(
                "{\"type\":\"weird\",\"amount\":\"12.00\",\"category\":\"不存在\","
                        + "\"account\":\"不存在\",\"occurredAt\":\"bad\"}");

        AiDraftVO draft = service.parse("随便记一笔", USER_ID);

        assertThat(draft.getType()).isEqualTo("expense");
        assertThat(draft.getAmount()).isEqualByComparingTo("12.00");
        assertThat(draft.getCategory()).isEqualTo("其他支出");
        assertThat(draft.getAccount()).isEqualTo("现金");
        assertThat(draft.getConfidence()).isEqualTo(0.5);
        assertThat(draft.getOccurredAt()).matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}");
    }

    @Test
    void failsWhenAmountIsZero() {
        when(llmClient.chat(any(), anyString(), anyString())).thenReturn(
                "{\"type\":\"expense\",\"amount\":0,\"category\":\"其他支出\",\"account\":\"现金\","
                        + "\"occurredAt\":\"2026-12-10 10:00\",\"note\":\"无法识别\",\"confidence\":0}");

        assertThatThrownBy(() -> service.parse("你好", USER_ID))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(50002);

        ArgumentCaptor<AiParseLog> captor = ArgumentCaptor.forClass(AiParseLog.class);
        verify(logMapper).insert(captor.capture());
        assertThat(captor.getValue().getSuccess()).isZero();
        assertThat(captor.getValue().getErrorMessage()).isEqualTo("无法识别这笔账");
    }

    @Test
    void fallsBackToRuleParserWhenLlmThrows() {
        when(llmClient.chat(any(), anyString(), anyString()))
                .thenThrow(new IllegalStateException("network down"));
        when(ruleBasedParser.parse("打车 20")).thenReturn(new AiDraftVO(
                "expense", new BigDecimal("20.00"), "交通", "现金",
                "2026-12-10 12:00", "打车", 0.6, "打车 20"));

        AiDraftVO draft = service.parse("打车 20", USER_ID);

        assertThat(draft.getType()).isEqualTo("expense");
        assertThat(draft.getAmount()).isEqualByComparingTo("20.00");
        assertThat(draft.getCategory()).isEqualTo("交通");

        ArgumentCaptor<AiParseLog> captor = ArgumentCaptor.forClass(AiParseLog.class);
        verify(logMapper).insert(captor.capture());
        assertThat(captor.getValue().getSuccess()).isEqualTo(1);
        assertThat(captor.getValue().getModel()).isEqualTo("rule-based");
    }

    @Test
    void skipsLlmWhenApiKeyIsBlank() {
        when(appSettingService.resolveAiConfig(USER_ID)).thenReturn(config(""));
        when(ruleBasedParser.parse("午餐 25")).thenReturn(new AiDraftVO(
                "expense", new BigDecimal("25.00"), "餐饮", "现金",
                "2026-12-10 12:00", "午餐", 0.6, "午餐 25"));

        AiDraftVO draft = service.parse("午餐 25", USER_ID);

        assertThat(draft.getCategory()).isEqualTo("餐饮");
        verify(llmClient, never()).chat(any(), anyString(), anyString());
    }

    @Test
    void includesCurrentUserCategoriesAndAccountsInSystemPrompt() {
        when(categoryMapper.selectList(any())).thenReturn(Arrays.asList(
                category(1L, "宠物", "expense"),
                category(2L, "工资", "income")));
        when(llmClient.chat(any(), anyString(), anyString())).thenReturn(
                "{\"type\":\"expense\",\"amount\":10,\"category\":\"宠物\",\"account\":\"微信\","
                        + "\"occurredAt\":\"2026-12-10 12:00\",\"confidence\":0.9}");

        service.parse("猫粮 10 元", USER_ID);

        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        verify(llmClient).chat(any(), promptCaptor.capture(), anyString());
        assertThat(promptCaptor.getValue())
                .contains("【当前用户可用账户】现金、微信、银行卡")
                .contains("【当前用户可用支出分类】宠物")
                .contains("【当前用户可用收入分类】工资");
    }

    private LlmConfig config(String apiKey) {
        return new LlmConfig("http://localhost:9/v1", apiKey, "test-model", 1000, 0);
    }

    private Account account(Long id, String name, int isDefault) {
        Account account = new Account();
        account.setId(id);
        account.setName(name);
        account.setIsDefault(isDefault);
        return account;
    }

    private Category category(Long id, String name, String type) {
        Category category = new Category();
        category.setId(id);
        category.setName(name);
        category.setType(type);
        return category;
    }
}