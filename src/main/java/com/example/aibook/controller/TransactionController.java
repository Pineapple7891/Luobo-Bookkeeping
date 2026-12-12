package com.example.aibook.controller;

import com.example.aibook.common.Result;
import com.example.aibook.model.dto.TransactionCreateRequest;
import com.example.aibook.model.dto.TransactionUpdateRequest;
import com.example.aibook.model.vo.TransactionVO;
import com.example.aibook.security.AuthContext;
import com.example.aibook.service.TransactionService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public Result<List<TransactionVO>> list(@RequestParam(required = false) String month,
                                            @RequestParam(required = false) String type) {
        return Result.ok(transactionService.listByMonth(AuthContext.currentUserId(), month, type));
    }

    @PostMapping
    public Result<TransactionVO> create(@Valid @RequestBody TransactionCreateRequest request) {
        return Result.ok(transactionService.create(request, AuthContext.currentUserId()));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody TransactionUpdateRequest request) {
        transactionService.update(id, request, AuthContext.currentUserId());
        return Result.ok(null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        transactionService.delete(id, AuthContext.currentUserId());
        return Result.ok(null);
    }
}