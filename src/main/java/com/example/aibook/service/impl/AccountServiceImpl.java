package com.example.aibook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.aibook.common.BusinessException;
import com.example.aibook.common.ErrorCode;
import com.example.aibook.mapper.AccountMapper;
import com.example.aibook.mapper.TransactionMapper;
import com.example.aibook.model.dto.AccountRequest;
import com.example.aibook.model.entity.Account;
import com.example.aibook.model.entity.TransactionRecord;
import com.example.aibook.model.vo.AccountVO;
import com.example.aibook.service.AccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountMapper accountMapper;
    private final TransactionMapper transactionMapper;

    public AccountServiceImpl(AccountMapper accountMapper, TransactionMapper transactionMapper) {
        this.accountMapper = accountMapper;
        this.transactionMapper = transactionMapper;
    }

    @Override
    public List<AccountVO> list(Long userId) {
        return accountMapper.selectList(new LambdaQueryWrapper<Account>()
                        .eq(Account::getUserId, userId)
                        .orderByDesc(Account::getIsDefault)
                        .orderByAsc(Account::getId))
                .stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AccountVO create(AccountRequest request, Long userId) {
        long existing = accountMapper.selectCount(
                new LambdaQueryWrapper<Account>().eq(Account::getUserId, userId));

        boolean makeDefault = Boolean.TRUE.equals(request.getIsDefault()) || existing == 0;
        if (makeDefault) {
            clearDefault(userId);
        }

        long now = System.currentTimeMillis();
        Account entity = new Account();
        entity.setUserId(userId);
        entity.setName(request.getName().trim());
        entity.setType(request.getType());
        entity.setBalanceMinor(toMinor(request.getBalance()));
        entity.setCurrency("CNY");
        entity.setIcon(request.getIcon());
        entity.setColor(request.getColor());
        entity.setIsDefault(makeDefault ? 1 : 0);
        entity.setDeleted(0);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        accountMapper.insert(entity);
        return toVO(entity);
    }

    @Override
    @Transactional
    public AccountVO update(Long id, AccountRequest request, Long userId) {
        Account entity = findOwned(id, userId);

        boolean makeDefault = request.getIsDefault() != null
                ? request.getIsDefault()
                : Integer.valueOf(1).equals(entity.getIsDefault());
        if (makeDefault && !Integer.valueOf(1).equals(entity.getIsDefault())) {
            clearDefault(userId);
        }

        entity.setName(request.getName().trim());
        entity.setType(request.getType());
        entity.setIcon(request.getIcon());
        entity.setColor(request.getColor());
        entity.setIsDefault(makeDefault ? 1 : 0);
        entity.setUpdatedAt(System.currentTimeMillis());
        accountMapper.updateById(entity);
        return toVO(entity);
    }

    @Override
    @Transactional
    public void delete(Long id, Long userId) {
        Account entity = findOwned(id, userId);
        long inUse = transactionMapper.selectCount(new LambdaQueryWrapper<TransactionRecord>()
                .eq(TransactionRecord::getAccountId, id)
                .eq(TransactionRecord::getUserId, userId));
        if (inUse > 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "该账户下还有账目，无法删除");
        }

        accountMapper.delete(new LambdaQueryWrapper<Account>()
                .eq(Account::getId, id)
                .eq(Account::getUserId, userId));

        // 默认账户被删除后，把默认标记交给剩余的第一个账户
        if (Integer.valueOf(1).equals(entity.getIsDefault())) {
            Account next = accountMapper.selectOne(new LambdaQueryWrapper<Account>()
                    .eq(Account::getUserId, userId)
                    .orderByAsc(Account::getId)
                    .last("LIMIT 1"));
            if (next != null) {
                next.setIsDefault(1);
                next.setUpdatedAt(System.currentTimeMillis());
                accountMapper.updateById(next);
            }
        }
    }

    private Account findOwned(Long id, Long userId) {
        Account entity = accountMapper.selectOne(new LambdaQueryWrapper<Account>()
                .eq(Account::getId, id)
                .eq(Account::getUserId, userId));
        if (entity == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "账户不存在");
        }
        return entity;
    }

    private void clearDefault(Long userId) {
        accountMapper.update(null, new LambdaUpdateWrapper<Account>()
                .eq(Account::getUserId, userId)
                .eq(Account::getIsDefault, 1)
                .set(Account::getIsDefault, 0));
    }

    private long toMinor(BigDecimal yuan) {
        if (yuan == null) {
            return 0L;
        }
        return yuan.multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();
    }

    private AccountVO toVO(Account entity) {
        BigDecimal balance = BigDecimal.valueOf(entity.getBalanceMinor(), 2);
        return new AccountVO(
                entity.getId(),
                entity.getName(),
                entity.getType(),
                balance,
                Integer.valueOf(1).equals(entity.getIsDefault()));
    }
}