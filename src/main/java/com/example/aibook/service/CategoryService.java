package com.example.aibook.service;

import com.example.aibook.model.dto.CategoryRequest;
import com.example.aibook.model.vo.CategoryVO;

import java.util.List;

public interface CategoryService {

    List<CategoryVO> list(Long userId);

    CategoryVO create(CategoryRequest request, Long userId);

    CategoryVO update(Long id, CategoryRequest request, Long userId);

    void delete(Long id, Long userId);
}