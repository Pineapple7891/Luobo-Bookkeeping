package com.example.aibook.service;

import com.example.aibook.model.dto.TransactionCreateRequest;
import com.example.aibook.model.dto.TransactionUpdateRequest;
import com.example.aibook.model.vo.TransactionVO;

import java.util.List;

public interface TransactionService {

    TransactionVO create(TransactionCreateRequest request, Long userId);

    void update(Long id, TransactionUpdateRequest request, Long userId);

    void delete(Long id, Long userId);

    List<TransactionVO> listByMonth(Long userId, String month, String type);
}