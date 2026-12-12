package com.example.aibook.service;

import com.example.aibook.common.TimeUtil;
import com.example.aibook.model.dto.TransactionCreateRequest;
import com.example.aibook.model.dto.TransactionUpdateRequest;
import com.example.aibook.model.vo.AccountVO;
import com.example.aibook.model.vo.CategoryVO;
import com.example.aibook.model.vo.TransactionVO;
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
class TransactionServiceTest {

    private static final long USER_ID = 1L;
    private static final Path DB_PATH =
            Paths.get("target", "test-transaction-" + UUID.randomUUID() + ".db").toAbsolutePath();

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
    private AccountService accountService;
    @Autowired
    private CategoryService categoryService;

    @Test
    void createsExpenseConvertsToMinorAndAdjustsBalance() {
        AccountVO cash = account("现金");
        CategoryVO food = category("餐饮", "expense");

        TransactionVO created = transactionService.create(
                request("expense", "35.5", cash.getId(), food.getId(), currentDateTime()), USER_ID);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getAmount()).isEqualByComparingTo("35.50");
        assertThat(created.getAccountName()).isEqualTo("现金");
        assertThat(created.getCategoryName()).isEqualTo("餐饮");

        assertThat(account("现金").getBalance()).isEqualByComparingTo("-35.50");
        assertThat(transactionService.listByMonth(USER_ID, currentMonth(), null))
                .extracting(TransactionVO::getId)
                .contains(created.getId());
        assertThat(transactionService.listByMonth(USER_ID, currentMonth(), "income")).isEmpty();
    }

    @Test
    void updateReversesOldEffectAndAppliesNewOne() {
        AccountVO cash = account("现金");
        AccountVO wechat = account("微信");
        CategoryVO food = category("餐饮", "expense");
        CategoryVO transport = category("交通", "expense");

        TransactionVO created = transactionService.create(
                request("expense", "35.5", cash.getId(), food.getId(), currentDateTime()), USER_ID);

        transactionService.update(created.getId(), new TransactionUpdateRequest(
                "expense", new BigDecimal("40.5"), wechat.getId(), transport.getId(),
                currentDateTime(), "taxi"), USER_ID);

        assertThat(account("现金").getBalance()).isEqualByComparingTo("0.00");
        assertThat(account("微信").getBalance()).isEqualByComparingTo("-40.50");
        assertThat(transactionService.listByMonth(USER_ID, currentMonth(), null).get(0).getCategoryName())
                .isEqualTo("交通");
    }

    @Test
    void deleteReversesBalance() {
        AccountVO cash = account("现金");
        CategoryVO food = category("餐饮", "expense");
        TransactionVO created = transactionService.create(
                request("expense", "20", cash.getId(), food.getId(), currentDateTime()), USER_ID);

        transactionService.delete(created.getId(), USER_ID);

        assertThat(account("现金").getBalance()).isEqualByComparingTo("0.00");
        assertThat(transactionService.listByMonth(USER_ID, currentMonth(), null)).isEmpty();
    }

    @Test
    void incomeIncreasesBalance() {
        AccountVO wechat = account("微信");
        CategoryVO salary = category("工资", "income");

        transactionService.create(
                request("income", "1000", wechat.getId(), salary.getId(), currentDateTime()), USER_ID);

        assertThat(account("微信").getBalance()).isEqualByComparingTo("1000.00");
        assertThat(transactionService.listByMonth(USER_ID, currentMonth(), "income")).hasSize(1);
    }

    @Test
    void filtersByMonthRange() {
        AccountVO cash = account("现金");
        CategoryVO food = category("餐饮", "expense");
        YearMonth previous = YearMonth.now(TimeUtil.ZONE).minusMonths(1);
        String previousDateTime = previous.atDay(15).atTime(12, 0).format(TimeUtil.DATE_TIME_FORMATTER);

        TransactionVO created = transactionService.create(
                request("expense", "10", cash.getId(), food.getId(), previousDateTime), USER_ID);

        assertThat(transactionService.listByMonth(USER_ID, previous.toString(), null))
                .extracting(TransactionVO::getId)
                .contains(created.getId());
        assertThat(transactionService.listByMonth(USER_ID, currentMonth(), null))
                .extracting(TransactionVO::getId)
                .doesNotContain(created.getId());
    }

    @Test
    void listsAllMonthsWhenMonthIsAll() {
        AccountVO cash = account("现金");
        CategoryVO food = category("餐饮", "expense");
        YearMonth earlier = YearMonth.now(TimeUtil.ZONE).minusMonths(4);
        String earlierDateTime = earlier.atDay(10).atTime(12, 0).format(TimeUtil.DATE_TIME_FORMATTER);

        TransactionVO created = transactionService.create(
                request("expense", "12", cash.getId(), food.getId(), earlierDateTime), USER_ID);

        assertThat(transactionService.listByMonth(USER_ID, "all", null))
                .extracting(TransactionVO::getId)
                .contains(created.getId());
    }

    private TransactionCreateRequest request(String type, String amount, Long accountId,
                                             Long categoryId, String occurredAt) {
        return new TransactionCreateRequest(
                type, new BigDecimal(amount), accountId, categoryId, occurredAt,
                "test", "manual", null, null);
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

    private String currentDateTime() {
        return LocalDate.now(TimeUtil.ZONE).atTime(12, 0).format(TimeUtil.DATE_TIME_FORMATTER);
    }
}