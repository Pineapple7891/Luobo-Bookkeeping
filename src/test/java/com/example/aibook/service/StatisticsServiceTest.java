package com.example.aibook.service;

import com.example.aibook.common.TimeUtil;
import com.example.aibook.model.dto.TransactionCreateRequest;
import com.example.aibook.model.vo.AccountVO;
import com.example.aibook.model.vo.CategoryVO;
import com.example.aibook.model.vo.MonthlyStatsVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class StatisticsServiceTest {

    private static final long USER_ID = 1L;
    private static final Path DB_PATH =
            Paths.get("target", "test-statistics-" + UUID.randomUUID() + ".db").toAbsolutePath();

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",
                () -> "jdbc:sqlite:" + DB_PATH.toString().replace('\\', '/'));
        registry.add("mybatis-plus.configuration.log-impl",
                () -> "org.apache.ibatis.logging.nologging.NoLoggingImpl");
    }

    @Autowired
    private TransactionService transactionService;
    @Autowired
    private StatisticsService statisticsService;
    @Autowired
    private AccountService accountService;
    @Autowired
    private CategoryService categoryService;

    @Test
    void aggregatesIncomeExpenseAndCategoryPercentages() {
        AccountVO cash = account("现金");
        CategoryVO food = category("餐饮", "expense");
        CategoryVO transport = category("交通", "expense");
        CategoryVO salary = category("工资", "income");

        create("expense", "100", cash.getId(), food.getId());
        create("expense", "50", cash.getId(), transport.getId());
        create("income", "1000", cash.getId(), salary.getId());

        MonthlyStatsVO stats = statisticsService.monthly(USER_ID, currentMonth());

        assertThat(stats.getMonth()).isEqualTo(currentMonth());
        assertThat(stats.getIncome()).isEqualByComparingTo("1000.00");
        assertThat(stats.getExpense()).isEqualByComparingTo("150.00");
        assertThat(stats.getBalance()).isEqualByComparingTo("850.00");
        assertThat(stats.getExpenseByCategory()).hasSize(2);

        MonthlyStatsVO.CategorySum first = stats.getExpenseByCategory().get(0);
        assertThat(first.getCategoryName()).isEqualTo("餐饮");
        assertThat(first.getAmount()).isEqualByComparingTo("100.00");
        assertThat(first.getPercent()).isEqualByComparingTo("66.7");

        MonthlyStatsVO.CategorySum second = stats.getExpenseByCategory().get(1);
        assertThat(second.getCategoryName()).isEqualTo("交通");
        assertThat(second.getAmount()).isEqualByComparingTo("50.00");
        assertThat(second.getPercent()).isEqualByComparingTo("33.3");
    }

    @Test
    void returnsZerosForEmptyMonth() {
        MonthlyStatsVO stats = statisticsService.monthly(USER_ID, currentMonth());

        assertThat(stats.getIncome()).isEqualByComparingTo("0");
        assertThat(stats.getExpense()).isEqualByComparingTo("0");
        assertThat(stats.getBalance()).isEqualByComparingTo("0");
        assertThat(stats.getExpenseByCategory()).isEmpty();
    }

    private void create(String type, String amount, Long accountId, Long categoryId) {
        transactionService.create(new TransactionCreateRequest(
                type, new BigDecimal(amount), accountId, categoryId,
                LocalDate.now(TimeUtil.ZONE).atTime(12, 0).format(TimeUtil.DATE_TIME_FORMATTER),
                "test", "manual", null, null), USER_ID);
    }

    private AccountVO account(String name) {
        return accountService.list(USER_ID).stream()
                .filter(account -> account.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("未找到测试数据"));
    }

    private CategoryVO category(String name, String type) {
        return categoryService.list(USER_ID).stream()
                .filter(category -> category.getName().equals(name) && category.getType().equals(type))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("未找到测试数据"));
    }

    private String currentMonth() {
        return YearMonth.now(TimeUtil.ZONE).toString();
    }
}