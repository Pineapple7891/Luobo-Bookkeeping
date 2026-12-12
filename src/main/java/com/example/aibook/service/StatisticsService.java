package com.example.aibook.service;

import com.example.aibook.model.vo.MonthlyStatsVO;

public interface StatisticsService {

    MonthlyStatsVO monthly(Long userId, String month);
}