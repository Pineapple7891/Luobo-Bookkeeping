package com.example.aibook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aibook.common.BusinessException;
import com.example.aibook.common.ErrorCode;
import com.example.aibook.common.TimeUtil;
import com.example.aibook.mapper.CategoryMapper;
import com.example.aibook.mapper.TransactionMapper;
import com.example.aibook.model.entity.Category;
import com.example.aibook.model.entity.TransactionRecord;
import com.example.aibook.model.vo.MonthlyStatsVO;
import com.example.aibook.service.StatisticsService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    private final TransactionMapper transactionMapper;
    private final CategoryMapper categoryMapper;

    public StatisticsServiceImpl(TransactionMapper transactionMapper, CategoryMapper categoryMapper) {
        this.transactionMapper = transactionMapper;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public MonthlyStatsVO monthly(Long userId, String month) {
        YearMonth yearMonth;
        try {
            yearMonth = TimeUtil.parseMonth(month);
        } catch (DateTimeParseException e) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "月份格式应为 yyyy-MM");
        }

        List<TransactionRecord> records = transactionMapper.selectList(
                new LambdaQueryWrapper<TransactionRecord>()
                        .eq(TransactionRecord::getUserId, userId)
                        .ge(TransactionRecord::getOccurredAt, TimeUtil.monthStart(yearMonth))
                        .lt(TransactionRecord::getOccurredAt, TimeUtil.nextMonthStart(yearMonth)));

        long incomeMinor = 0;
        long expenseMinor = 0;
        Map<Long, Long> expenseByCategory = new HashMap<>();

        for (TransactionRecord record : records) {
            if ("income".equals(record.getType())) {
                incomeMinor += record.getAmountMinor();
            } else {
                expenseMinor += record.getAmountMinor();
                Long categoryId = record.getCategoryId() == null ? 0L : record.getCategoryId();
                expenseByCategory.merge(categoryId, record.getAmountMinor(), Long::sum);
            }
        }

        Map<Long, String> categoryNames = categoryMapper.selectList(
                        new LambdaQueryWrapper<Category>().eq(Category::getUserId, userId))
                .stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        BigDecimal expense = BigDecimal.valueOf(expenseMinor, 2);
        final long expenseTotal = expenseMinor;
        List<MonthlyStatsVO.CategorySum> sums = expenseByCategory.entrySet().stream()
                .map(entry -> {
                    BigDecimal amount = BigDecimal.valueOf(entry.getValue(), 2);
                    BigDecimal percent = expenseTotal == 0
                            ? BigDecimal.ZERO
                            : amount.multiply(BigDecimal.valueOf(100))
                                    .divide(expense, 1, RoundingMode.HALF_UP);
                    String name = entry.getKey() == 0L
                            ? "未分类"
                            : categoryNames.getOrDefault(entry.getKey(), "已删除分类");
                    return new MonthlyStatsVO.CategorySum(name, amount, percent);
                })
                .sorted(Comparator.comparing(MonthlyStatsVO.CategorySum::getAmount).reversed())
                .collect(Collectors.toList());

        return new MonthlyStatsVO(
                yearMonth.toString(),
                BigDecimal.valueOf(incomeMinor, 2),
                expense,
                BigDecimal.valueOf(incomeMinor - expenseMinor, 2),
                sums);
    }
}