package com.example.aibook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aibook.common.BusinessException;
import com.example.aibook.common.ErrorCode;
import com.example.aibook.mapper.CategoryMapper;
import com.example.aibook.mapper.TransactionMapper;
import com.example.aibook.model.dto.CategoryRequest;
import com.example.aibook.model.entity.Category;
import com.example.aibook.model.entity.TransactionRecord;
import com.example.aibook.model.vo.CategoryVO;
import com.example.aibook.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final TransactionMapper transactionMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper, TransactionMapper transactionMapper) {
        this.categoryMapper = categoryMapper;
        this.transactionMapper = transactionMapper;
    }

    @Override
    public List<CategoryVO> list(Long userId) {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                        .eq(Category::getUserId, userId)
                        .orderByAsc(Category::getType)
                        .orderByAsc(Category::getSortOrder)
                        .orderByAsc(Category::getId))
                .stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CategoryVO create(CategoryRequest request, Long userId) {
        long now = System.currentTimeMillis();
        Category entity = new Category();
        entity.setUserId(userId);
        entity.setName(request.getName().trim());
        entity.setType(request.getType());
        entity.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        entity.setIcon(request.getIcon());
        entity.setColor(request.getColor());
        entity.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        entity.setDeleted(0);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        categoryMapper.insert(entity);
        return toVO(entity);
    }

    @Override
    @Transactional
    public CategoryVO update(Long id, CategoryRequest request, Long userId) {
        Category entity = findOwned(id, userId);
        entity.setName(request.getName().trim());
        entity.setType(request.getType());
        entity.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        entity.setIcon(request.getIcon());
        entity.setColor(request.getColor());
        entity.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        entity.setUpdatedAt(System.currentTimeMillis());
        categoryMapper.updateById(entity);
        return toVO(entity);
    }

    @Override
    @Transactional
    public void delete(Long id, Long userId) {
        findOwned(id, userId);
        long inUse = transactionMapper.selectCount(new LambdaQueryWrapper<TransactionRecord>()
                .eq(TransactionRecord::getCategoryId, id)
                .eq(TransactionRecord::getUserId, userId));
        if (inUse > 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "该分类下还有账目，无法删除");
        }
        categoryMapper.delete(new LambdaQueryWrapper<Category>()
                .eq(Category::getId, id)
                .eq(Category::getUserId, userId));
    }

    private Category findOwned(Long id, Long userId) {
        Category entity = categoryMapper.selectOne(new LambdaQueryWrapper<Category>()
                .eq(Category::getId, id)
                .eq(Category::getUserId, userId));
        if (entity == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "分类不存在");
        }
        return entity;
    }

    private CategoryVO toVO(Category entity) {
        return new CategoryVO(
                entity.getId(),
                entity.getName(),
                entity.getType(),
                entity.getIcon(),
                entity.getColor(),
                entity.getSortOrder());
    }
}