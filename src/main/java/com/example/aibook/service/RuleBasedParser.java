package com.example.aibook.service;

import com.example.aibook.common.TimeUtil;
import com.example.aibook.model.vo.AiDraftVO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * LLM 不可用时的规则兜底解析器。
 */
@Component
public class RuleBasedParser {

    private static final Pattern AMOUNT = Pattern.compile("(\\d+(?:\\.\\d{1,2})?)");
    private static final Pattern MONTH_DAY = Pattern.compile("(\\d{1,2})月(\\d{1,2})日");

    private static final List<String> INCOME_WORDS =
            Arrays.asList("收到", "到账", "工资", "奖金", "赚", "入账", "退款", "收益", "利息");

    private static final List<KeywordCategory> EXPENSE_CATEGORIES = Arrays.asList(
            new KeywordCategory("餐饮",
                    Arrays.asList("餐", "饭", "早餐", "午餐", "晚餐", "外卖", "奶茶", "咖啡", "买菜", "菜", "食堂", "零食", "水果")),
            new KeywordCategory("交通",
                    Arrays.asList("打车", "地铁", "公交", "加油", "停车", "高铁", "火车", "机票", "车费", "出租")),
            new KeywordCategory("居家",
                    Arrays.asList("房租", "水电", "物业", "管理费", "家居", "家具", "装修", "燃气")),
            new KeywordCategory("娱乐",
                    Arrays.asList("电影", "游戏", "ktv", "娱乐", "演唱会", "门票")),
            new KeywordCategory("医疗",
                    Arrays.asList("药", "医院", "感冒", "看病", "体检", "挂号")),
            new KeywordCategory("学习",
                    Arrays.asList("书", "课程", "学习", "培训", "学费", "考试")),
            new KeywordCategory("人情",
                    Arrays.asList("份子", "红包", "请客", "礼物")),
            new KeywordCategory("购物",
                    Arrays.asList("买", "购", "淘宝", "京东", "便利店", "超市", "商场", "键盘", "衣服", "鞋"))
    );

    private static final List<KeywordCategory> INCOME_CATEGORIES = Arrays.asList(
            new KeywordCategory("工资", Arrays.asList("工资", "薪水")),
            new KeywordCategory("奖金", Arrays.asList("奖金", "年终奖")),
            new KeywordCategory("理财", Arrays.asList("理财", "收益", "利息", "基金", "股票"))
    );

    public AiDraftVO parse(String text) {
        String raw = text == null ? "" : text.trim();
        if (raw.isEmpty()) {
            return null;
        }

        BigDecimal amount = extractAmount(raw);
        if (amount == null || amount.signum() <= 0) {
            return null;
        }

        String lower = raw.toLowerCase();
        boolean income = INCOME_WORDS.stream().anyMatch(lower::contains);
        String type = income ? "income" : "expense";

        String category = matchCategory(lower, income);
        String account = matchAccount(lower);
        String occurredAt = resolveDateTime(raw);

        return new AiDraftVO(
                type,
                amount.setScale(2, java.math.RoundingMode.HALF_UP),
                category,
                account,
                occurredAt,
                truncate(raw, 30),
                0.6,
                raw);
    }

    private BigDecimal extractAmount(String raw) {
        // 先去掉日期表达式，避免把 "3月5日" 中的 3 当成金额
        String cleaned = MONTH_DAY.matcher(raw).replaceAll(" ");
        for (String word : Arrays.asList("今天", "昨天", "前天")) {
            cleaned = cleaned.replace(word, " ");
        }
        Matcher matcher = AMOUNT.matcher(cleaned);
        if (!matcher.find()) {
            return null;
        }
        try {
            return new BigDecimal(matcher.group(1));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String matchCategory(String lower, boolean income) {
        List<KeywordCategory> source = income ? INCOME_CATEGORIES : EXPENSE_CATEGORIES;
        for (KeywordCategory keywordCategory : source) {
            for (String keyword : keywordCategory.keywords) {
                if (lower.contains(keyword)) {
                    return keywordCategory.name;
                }
            }
        }
        return income ? "其他收入" : "其他支出";
    }

    private String matchAccount(String lower) {
        if (lower.contains("微信")) {
            return "微信";
        }
        if (lower.contains("支付宝")) {
            return "支付宝";
        }
        if (lower.contains("银行卡") || lower.contains("银行")) {
            return "银行卡";
        }
        return "现金";
    }

    private String resolveDateTime(String raw) {
        LocalDate date = LocalDate.now(TimeUtil.ZONE);
        Matcher matcher = MONTH_DAY.matcher(raw);
        if (matcher.find()) {
            try {
                int month = Integer.parseInt(matcher.group(1));
                int day = Integer.parseInt(matcher.group(2));
                date = LocalDate.of(date.getYear(), month, day);
            } catch (RuntimeException ignored) {
                // 非法日期保留今天
            }
        } else if (raw.contains("前天")) {
            date = date.minusDays(2);
        } else if (raw.contains("昨天")) {
            date = date.minusDays(1);
        }

        LocalTime time = LocalTime.now(TimeUtil.ZONE).withSecond(0).withNano(0);
        return LocalDateTime.of(date, time).format(TimeUtil.DATE_TIME_FORMATTER);
    }

    private String truncate(String value, int maxLength) {
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }

    private static final class KeywordCategory {

        private final String name;
        private final List<String> keywords;

        private KeywordCategory(String name, List<String> keywords) {
            this.name = name;
            this.keywords = keywords;
        }
    }
}