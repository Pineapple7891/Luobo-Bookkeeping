package com.example.aibook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aibook.common.BusinessException;
import com.example.aibook.common.ErrorCode;
import com.example.aibook.common.TimeUtil;
import com.example.aibook.mapper.AccountMapper;
import com.example.aibook.mapper.CategoryMapper;
import com.example.aibook.mapper.TransactionMapper;
import com.example.aibook.model.dto.TransactionCreateRequest;
import com.example.aibook.model.dto.TransactionUpdateRequest;
import com.example.aibook.model.entity.Account;
import com.example.aibook.model.entity.Category;
import com.example.aibook.model.entity.TransactionRecord;
import com.example.aibook.model.vo.TransactionVO;
import com.example.aibook.service.TransactionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Collections;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionMapper transactionMapper;
    private final AccountMapper accountMapper;
    private final CategoryMapper categoryMapper;

    public TransactionServiceImpl(TransactionMapper transactionMapper,
                                  AccountMapper accountMapper,
                                  CategoryMapper categoryMapper) {
        this.transactionMapper = transactionMapper;
        this.accountMapper = accountMapper;
        this.categoryMapper = categoryMapper;
    }

    @Override
    @Transactional
    public TransactionVO create(TransactionCreateRequest request, Long userId) {
        Account account = findAccount(request.getAccountId(), userId);
        Category category = findCategory(request.getCategoryId(), userId, request.getType());

        long now = System.currentTimeMillis();
        TransactionRecord entity = new TransactionRecord();
        entity.setUserId(userId);
        entity.setAccountId(account.getId());
        entity.setCategoryId(category == null ? null : category.getId());
        entity.setType(request.getType());
        entity.setAmountMinor(toMinor(request.getAmount()));
        entity.setOccurredAt(parseOccurredAt(request.getOccurredAt()));
        entity.setNote(request.getNote());
        entity.setSource(request.getSource() == null ? "manual" : request.getSource());
        entity.setConfidence(request.getConfidence());
        entity.setRawText(request.getRawText());
        entity.setDeleted(0);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        transactionMapper.insert(entity);

        applyBalance(account, entity.getType(), entity.getAmountMinor(), 1, now);

        return toVO(entity, account.getName(), category == null ? null : category.getName());
    }

    @Override
    @Transactional
    public void update(Long id, TransactionUpdateRequest request, Long userId) {
        TransactionRecord entity = findOwned(id, userId);
        Account oldAccount = findAccount(entity.getAccountId(), userId);
        long now = System.currentTimeMillis();

        // 先冲销旧账目对余额的影响
        applyBalance(oldAccount, entity.getType(), entity.getAmountMinor(), -1, now);

        Account newAccount = findAccount(request.getAccountId(), userId);
        Category newCategory = findCategory(request.getCategoryId(), userId, request.getType());

        entity.setType(request.getType());
        entity.setAmountMinor(toMinor(request.getAmount()));
        entity.setAccountId(newAccount.getId());
        entity.setCategoryId(newCategory == null ? null : newCategory.getId());
        entity.setOccurredAt(parseOccurredAt(request.getOccurredAt()));
        entity.setNote(request.getNote());
        entity.setUpdatedAt(now);
        transactionMapper.updateById(entity);

        applyBalance(newAccount, entity.getType(), entity.getAmountMinor(), 1, now);
    }

    @Override
    @Transactional
    public void delete(Long id, Long userId) {
        TransactionRecord entity = findOwned(id, userId);
        Account account = findAccount(entity.getAccountId(), userId);
        long now = System.currentTimeMillis();

        applyBalance(account, entity.getType(), entity.getAmountMinor(), -1, now);
        transactionMapper.deleteById(id);
    }

    @Override
    public List<TransactionVO> listByMonth(Long userId, String month, String type) {
        boolean allMonths = "all".equalsIgnoreCase(month == null ? "" : month.trim());
        String filterType = normalizeTypeFilter(type);

        LambdaQueryWrapper<TransactionRecord> wrapper = new LambdaQueryWrapper<TransactionRecord>()
                .eq(TransactionRecord::getUserId, userId)
                .orderByDesc(TransactionRecord::getOccurredAt)
                .orderByDesc(TransactionRecord::getId);
        if (!allMonths) {
            YearMonth yearMonth = parseMonth(month);
            wrapper.ge(TransactionRecord::getOccurredAt, TimeUtil.monthStart(yearMonth))
                    .lt(TransactionRecord::getOccurredAt, TimeUtil.nextMonthStart(yearMonth));
        }
        if (filterType != null) {
            wrapper.eq(TransactionRecord::getType, filterType);
        }

        List<TransactionRecord> records = transactionMapper.selectList(wrapper);
        if (records.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, String> accountNames = accountMapper.selectList(new LambdaQueryWrapper<Account>()
                        .eq(Account::getUserId, userId))
                .stream()
                .collect(Collectors.toMap(Account::getId, Account::getName));
        Map<Long, String> categoryNames = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                        .eq(Category::getUserId, userId))
                .stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        return records.stream()
                .map(record -> toVO(record,
                        accountNames.getOrDefault(record.getAccountId(), "已删除账户"),
                        record.getCategoryId() == null
                                ? null
                                : categoryNames.getOrDefault(record.getCategoryId(), "已删除分类")))
                .collect(Collectors.toList());
    }

    private TransactionRecord findOwned(Long id, Long userId) {
        TransactionRecord entity = transactionMapper.selectOne(new LambdaQueryWrapper<TransactionRecord>()
                .eq(TransactionRecord::getId, id)
                .eq(TransactionRecord::getUserId, userId));
        if (entity == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "账目不存在");
        }
        return entity;
    }

    private Account findAccount(Long accountId, Long userId) {
        Account account = accountMapper.selectOne(new LambdaQueryWrapper<Account>()
                .eq(Account::getId, accountId)
                .eq(Account::getUserId, userId));
        if (account == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "账户不存在");
        }
        return account;
    }

    private Category findCategory(Long categoryId, Long userId, String txType) {
        if (categoryId == null) {
            return null;
        }
        Category category = categoryMapper.selectOne(new LambdaQueryWrapper<Category>()
                .eq(Category::getId, categoryId)
                .eq(Category::getUserId, userId));
        if (category == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "分类不存在");
        }
        if (!category.getType().equals(txType)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "分类与收支类型不匹配");
        }
        return category;
    }

    private void applyBalance(Account account, String type, long amountMinor, int sign, long now) {
        long delta = "income".equals(type) ? amountMinor : -amountMinor;
        account.setBalanceMinor(account.getBalanceMinor() + sign * delta);
        account.setUpdatedAt(now);
        accountMapper.updateById(account);
    }

    private long toMinor(BigDecimal amount) {
        try {
            return amount.multiply(BigDecimal.valueOf(100))
                    .setScale(0, RoundingMode.HALF_UP)
                    .longValueExact();
        } catch (ArithmeticException e) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "金额不合法");
        }
    }

    private long parseOccurredAt(String occurredAt) {
        try {
            return TimeUtil.toEpochMillis(occurredAt);
        } catch (RuntimeException e) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "时间格式应为 yyyy-MM-dd HH:mm");
        }
    }

    private YearMonth parseMonth(String month) {
        try {
            return TimeUtil.parseMonth(month);
        } catch (DateTimeParseException e) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "月份格式应为 yyyy-MM");
        }
    }

    private String normalizeTypeFilter(String type) {
        if (type == null || type.trim().isEmpty() || "all".equals(type)) {
            return null;
        }
        if (!"expense".equals(type) && !"income".equals(type)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "收支类型不合法");
        }
        return type;
    }

    private TransactionVO toVO(TransactionRecord entity, String accountName, String categoryName) {
        return new TransactionVO(
                entity.getId(),
                entity.getType(),
                BigDecimal.valueOf(entity.getAmountMinor(), 2),
                accountName,
                categoryName,
                TimeUtil.format(entity.getOccurredAt()),
                entity.getNote(),
                entity.getSource());
    }
}