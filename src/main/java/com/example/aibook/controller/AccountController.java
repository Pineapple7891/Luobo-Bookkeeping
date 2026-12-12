package com.example.aibook.controller;

import com.example.aibook.common.Result;
import com.example.aibook.model.dto.AccountRequest;
import com.example.aibook.model.vo.AccountVO;
import com.example.aibook.security.AuthContext;
import com.example.aibook.service.AccountService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public Result<List<AccountVO>> list() {
        return Result.ok(accountService.list(AuthContext.currentUserId()));
    }

    @PostMapping
    public Result<AccountVO> create(@Valid @RequestBody AccountRequest request) {
        return Result.ok(accountService.create(request, AuthContext.currentUserId()));
    }

    @PutMapping("/{id}")
    public Result<AccountVO> update(@PathVariable Long id, @Valid @RequestBody AccountRequest request) {
        return Result.ok(accountService.update(id, request, AuthContext.currentUserId()));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        accountService.delete(id, AuthContext.currentUserId());
        return Result.ok(null);
    }
}