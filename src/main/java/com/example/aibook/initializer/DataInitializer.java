package com.example.aibook.initializer;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aibook.mapper.AppUserMapper;
import com.example.aibook.model.entity.AppUser;
import com.example.aibook.security.PasswordUtil;
import com.example.aibook.service.UserSeedService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 首次启动写入演示用户，并为其准备默认账户与分类。所有写入均幂等。
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "123456";

    private final AppUserMapper userMapper;
    private final UserSeedService userSeedService;

    public DataInitializer(AppUserMapper userMapper, UserSeedService userSeedService) {
        this.userMapper = userMapper;
        this.userSeedService = userSeedService;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        AppUser admin = initAdmin();
        userSeedService.seedDefaults(admin.getId());

        log.info("数据初始化完成，演示用户 {} 已就绪（首次部署请登录后立即修改默认密码）", ADMIN_USERNAME);
    }

    private AppUser initAdmin() {
        AppUser admin = userMapper.selectOne(new LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getUsername, ADMIN_USERNAME));
        if (admin != null) {
            return admin;
        }

        long now = System.currentTimeMillis();
        String salt = PasswordUtil.generateSalt();
        admin = new AppUser();
        admin.setUsername(ADMIN_USERNAME);
        admin.setSalt(salt);
        admin.setPasswordHash(PasswordUtil.hash(ADMIN_PASSWORD, salt));
        admin.setDefaultCurrency("CNY");
        admin.setCreatedAt(now);
        admin.setUpdatedAt(now);
        userMapper.insert(admin);

        if (admin.getId() == null) {
            admin = userMapper.selectOne(new LambdaQueryWrapper<AppUser>()
                    .eq(AppUser::getUsername, ADMIN_USERNAME));
        }
        return admin;
    }
}