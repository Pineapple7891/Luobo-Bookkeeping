package com.example.aibook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aibook.mapper.AccountMapper;
import com.example.aibook.mapper.CategoryMapper;
import com.example.aibook.model.entity.Account;
import com.example.aibook.model.entity.Category;
import com.example.aibook.service.UserSeedService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * 默认账户与分类的幂等种子数据。独立成 Bean，保证注册流程里 @Transactional 传播生效。
 */
@Service
public class UserSeedServiceImpl implements UserSeedService {

    private final AccountMapper accountMapper;
    private final CategoryMapper categoryMapper;

    public UserSeedServiceImpl(AccountMapper accountMapper, CategoryMapper categoryMapper) {
        this.accountMapper = accountMapper;
        this.categoryMapper = categoryMapper;
    }

    @Override
    @Transactional
    public void seedDefaults(long userId) {
        long now = System.currentTimeMillis();
        seedAccounts(userId, now);
        seedCategories(userId, now);
    }

    private void seedAccounts(long userId, long now) {
        long count = accountMapper.selectCount(new LambdaQueryWrapper<Account>()
                .eq(Account::getUserId, userId));
        if (count > 0) {
            return;
        }

        createAccount(userId, "现金", "cash", "💵", "#C67E48", 1, now);
        createAccount(userId, "微信", "wechat", "💚", "#19BE6B", 0, now);
        createAccount(userId, "支付宝", "alipay", "💙", "#1677FF", 0, now);
        createAccount(userId, "银行卡", "bank", "💳", "#8E8E93", 0, now);
    }

    private void createAccount(long userId, String name, String type, String icon, String color,
                               int isDefault, long now) {
        Account account = new Account();
        account.setUserId(userId);
        account.setName(name);
        account.setType(type);
        account.setBalanceMinor(0L);
        account.setCurrency("CNY");
        account.setIcon(icon);
        account.setColor(color);
        account.setIsDefault(isDefault);
        account.setDeleted(0);
        account.setCreatedAt(now);
        account.setUpdatedAt(now);
        accountMapper.insert(account);
    }

    private void seedCategories(long userId, long now) {
        long count = categoryMapper.selectCount(new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, userId));
        if (count > 0) {
            return;
        }

        List<Seed> expense = Arrays.asList(
                new Seed("餐饮", "🍜", "#F2994A"),
                new Seed("交通", "🚇", "#56CCF2"),
                new Seed("购物", "🛍️", "#BB6BD9"),
                new Seed("居家", "🏠", "#27AE60"),
                new Seed("娱乐", "🎮", "#EB5757"),
                new Seed("医疗", "💊", "#2D9CDB"),
                new Seed("学习", "📚", "#6FCF97"),
                new Seed("人情", "🧧", "#F2C94C"),
                new Seed("其他支出", "📦", "#BDBDBD")
        );
        List<Seed> income = Arrays.asList(
                new Seed("工资", "💰", "#27AE60"),
                new Seed("奖金", "🎁", "#F2C94C"),
                new Seed("理财", "📈", "#2D9CDB"),
                new Seed("其他收入", "💵", "#9B51E0")
        );

        insertCategories(userId, "expense", expense, now);
        insertCategories(userId, "income", income, now);
    }

    private void insertCategories(long userId, String type, List<Seed> seeds, long now) {
        int order = 1;
        for (Seed seed : seeds) {
            Category category = new Category();
            category.setUserId(userId);
            category.setName(seed.name);
            category.setType(type);
            category.setParentId(0L);
            category.setIcon(seed.icon);
            category.setColor(seed.color);
            category.setSortOrder(order++);
            category.setDeleted(0);
            category.setCreatedAt(now);
            category.setUpdatedAt(now);
            categoryMapper.insert(category);
        }
    }

    private static final class Seed {

        private final String name;
        private final String icon;
        private final String color;

        private Seed(String name, String icon, String color) {
            this.name = name;
            this.icon = icon;
            this.color = color;
        }
    }
}