package com.example.aibook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.aibook.model.entity.AppSetting;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AppSettingMapper extends BaseMapper<AppSetting> {
}