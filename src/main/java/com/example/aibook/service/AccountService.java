package com.example.aibook.service;

import com.example.aibook.model.dto.AccountRequest;
import com.example.aibook.model.vo.AccountVO;

import java.util.List;

public interface AccountService {

    List<AccountVO> list(Long userId);

    AccountVO create(AccountRequest request, Long userId);

    AccountVO update(Long id, AccountRequest request, Long userId);

    void delete(Long id, Long userId);
}