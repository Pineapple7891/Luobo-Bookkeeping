package com.example.aibook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.aibook.model.entity.TransactionRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TransactionMapper extends BaseMapper<TransactionRecord> {
}