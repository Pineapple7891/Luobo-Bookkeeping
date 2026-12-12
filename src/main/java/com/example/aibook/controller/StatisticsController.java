package com.example.aibook.controller;

import com.example.aibook.common.Result;
import com.example.aibook.model.vo.MonthlyStatsVO;
import com.example.aibook.security.AuthContext;
import com.example.aibook.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/monthly")
    public Result<MonthlyStatsVO> monthly(@RequestParam(required = false) String month) {
        return Result.ok(statisticsService.monthly(AuthContext.currentUserId(), month));
    }
}