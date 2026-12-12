package com.example.aibook.service;

import com.example.aibook.common.TimeUtil;
import com.example.aibook.model.vo.AiDraftVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class RuleBasedParserTest {

    private final RuleBasedParser parser = new RuleBasedParser();

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("cases")
    void parsesChineseExpressions(String input, String type, String amount, String category) {
        AiDraftVO draft = parser.parse(input);

        assertThat(draft).isNotNull();
        assertThat(draft.getType()).isEqualTo(type);
        assertThat(draft.getAmount()).isEqualByComparingTo(new BigDecimal(amount));
        assertThat(draft.getCategory()).isEqualTo(category);
        assertThat(draft.getConfidence()).isEqualTo(0.6);
        assertThat(draft.getRawText()).isEqualTo(input);
    }

    static Stream<Arguments> cases() {
        return Stream.of(
                Arguments.of("午餐 25 块", "expense", "25", "餐饮"),
                Arguments.of("昨天打车 38.5 元 支付宝", "expense", "38.5", "交通"),
                Arguments.of("工资到账 12000", "income", "12000", "工资"),
                Arguments.of("买了个键盘 299", "expense", "299", "购物"),
                Arguments.of("今天买菜 86.3", "expense", "86.3", "餐饮"),
                Arguments.of("管理费 1500", "expense", "1500", "居家"),
                Arguments.of("电影票 45", "expense", "45", "娱乐"),
                Arguments.of("感冒药 32", "expense", "32", "医疗"),
                Arguments.of("买书 78", "expense", "78", "学习"),
                Arguments.of("随份子 500", "expense", "500", "人情"),
                Arguments.of("前天加油 300 银行卡", "expense", "300", "交通"),
                Arguments.of("3月5日午饭 20", "expense", "20", "餐饮"),
                Arguments.of("奖金 8000", "income", "8000", "奖金"),
                Arguments.of("理财收益 120.5", "income", "120.5", "理财"),
                Arguments.of("刚才 便利店 15.5", "expense", "15.5", "购物"),
                Arguments.of("地铁 6 元", "expense", "6", "交通"),
                Arguments.of("奶茶 18 微信", "expense", "18", "餐饮"),
                Arguments.of("收到退款 99", "income", "99", "其他收入")
        );
    }

    @Test
    void matchesAccountKeywords() {
        assertThat(parser.parse("昨天打车 38.5 元 支付宝").getAccount()).isEqualTo("支付宝");
        assertThat(parser.parse("前天加油 300 银行卡").getAccount()).isEqualTo("银行卡");
        assertThat(parser.parse("奶茶 18 微信").getAccount()).isEqualTo("微信");
        assertThat(parser.parse("地铁 6 元").getAccount()).isEqualTo("现金");
    }

    @Test
    void resolvesRelativeAndExplicitDates() {
        String yesterday = LocalDate.now(TimeUtil.ZONE).minusDays(1).toString();
        String dayBeforeYesterday = LocalDate.now(TimeUtil.ZONE).minusDays(2).toString();
        String explicitDate = LocalDate.now(TimeUtil.ZONE).getYear() + "-03-05";

        assertThat(parser.parse("昨天午餐 20").getOccurredAt()).startsWith(yesterday);
        assertThat(parser.parse("前天加油 300").getOccurredAt()).startsWith(dayBeforeYesterday);
        assertThat(parser.parse("3月5日午饭 20").getOccurredAt()).startsWith(explicitDate);
    }

    @Test
    void returnsNullWhenNoAmountCanBeFound() {
        assertThat(parser.parse("你好")).isNull();
        assertThat(parser.parse("天气不错")).isNull();
    }
}