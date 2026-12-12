package com.example.aibook.service;

import com.example.aibook.common.BusinessException;
import com.example.aibook.common.ErrorCode;
import com.example.aibook.model.vo.AccountVO;
import com.example.aibook.model.vo.AuthUserVO;
import com.example.aibook.model.vo.CategoryVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class AuthServiceTest {

    private static final Path DB_PATH =
            Paths.get("target", "test-auth-" + UUID.randomUUID() + ".db").toAbsolutePath();

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",
                () -> "jdbc:sqlite:" + DB_PATH.toString().replace('\\', '/'));
        registry.add("mybatis-plus.configuration.log-impl",
                () -> "org.apache.ibatis.logging.nologging.NoLoggingImpl");
    }

    @Autowired
    private AuthService authService;
    @Autowired
    private AccountService accountService;
    @Autowired
    private CategoryService categoryService;

    @Test
    void registerCreatesUserWithDefaultAccountsAndCategories() {
        AuthUserVO user = authService.register("alice", "secret123");

        assertThat(user.getId()).isNotNull();
        assertThat(user.getUsername()).isEqualTo("alice");

        List<AccountVO> accounts = accountService.list(user.getId());
        List<CategoryVO> categories = categoryService.list(user.getId());

        assertThat(accounts).hasSize(4);
        assertThat(categories).hasSize(13);
        assertThat(accounts).extracting(AccountVO::getName)
                .containsExactlyInAnyOrder("现金", "微信", "支付宝", "银行卡");
    }

    @Test
    void loginSucceedsWithCorrectPassword() {
        AuthUserVO registered = authService.register("bob", "secret123");

        AuthUserVO loggedIn = authService.login("bob", "secret123");

        assertThat(loggedIn.getId()).isEqualTo(registered.getId());
        assertThat(loggedIn.getUsername()).isEqualTo("bob");
    }

    @Test
    void loginRejectsWrongPassword() {
        authService.register("carol", "secret123");

        assertThatThrownBy(() -> authService.login("carol", "wrong-password"))
                .isInstanceOf(BusinessException.class)
                .hasMessage(ErrorCode.LOGIN_FAILED.getMessage());
    }

    @Test
    void loginRejectsUnknownUserWithSameMessage() {
        assertThatThrownBy(() -> authService.login("nobody", "whatever"))
                .isInstanceOf(BusinessException.class)
                .hasMessage(ErrorCode.LOGIN_FAILED.getMessage());
    }

    @Test
    void registerRejectsDuplicateUsername() {
        authService.register("dave", "secret123");

        assertThatThrownBy(() -> authService.register("dave", "another123"))
                .isInstanceOf(BusinessException.class)
                .hasMessage(ErrorCode.USERNAME_EXISTS.getMessage());
    }

    @Test
    void changePasswordRejectsWrongOldPassword() {
        AuthUserVO user = authService.register("erin", "secret123");

        assertThatThrownBy(() -> authService.changePassword(user.getId(), "wrong-old", "newpass123"))
                .isInstanceOf(BusinessException.class)
                .hasMessage(ErrorCode.PASSWORD_MISMATCH.getMessage());
    }

    @Test
    void changePasswordUpdatesLoginCredentials() {
        AuthUserVO user = authService.register("frank", "secret123");

        authService.changePassword(user.getId(), "secret123", "newpass456");

        assertThat(authService.login("frank", "newpass456").getId()).isEqualTo(user.getId());
        assertThatThrownBy(() -> authService.login("frank", "secret123"))
                .isInstanceOf(BusinessException.class)
                .hasMessage(ErrorCode.LOGIN_FAILED.getMessage());
    }

    @Test
    void usersAreIsolated() {
        AuthUserVO alice = authService.register("userA", "secret123");
        AuthUserVO bob = authService.register("userB", "secret123");

        assertThat(alice.getId()).isNotEqualTo(bob.getId());

        List<Long> aliceAccountIds = accountService.list(alice.getId()).stream()
                .map(AccountVO::getId)
                .collect(Collectors.toList());
        List<Long> bobAccountIds = accountService.list(bob.getId()).stream()
                .map(AccountVO::getId)
                .collect(Collectors.toList());

        assertThat(aliceAccountIds).doesNotContainAnyElementsOf(bobAccountIds);
    }
}