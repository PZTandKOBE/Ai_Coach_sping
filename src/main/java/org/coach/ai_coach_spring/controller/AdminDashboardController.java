package org.coach.ai_coach_spring.controller;

import org.coach.ai_coach_spring.common.api.Result;
import org.coach.ai_coach_spring.service.AdminDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
public class AdminDashboardController {

    @Autowired
    private AdminDashboardService adminDashboardService;

    /**
     * GET /api/v1/admin/dashboard/stats
     * 监控大盘：拉取基础统计看板指标
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = adminDashboardService.getDashboardStats();
        return Result.success(stats);
    }

    /**
     * GET /api/v1/admin/dashboard/token-trend
     * 监控大盘：拉取大模型 7 天内按天聚合的 Token 开销走势
     */
    @GetMapping("/token-trend")
    public Result<Map<String, Object>> getTokenTrend() {
        Map<String, Object> trend = adminDashboardService.getTokenTrend();
        return Result.success(trend);
    }
}