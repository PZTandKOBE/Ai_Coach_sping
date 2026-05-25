package org.coach.ai_coach_spring.service;

import java.util.Map;

public interface AdminDashboardService {

    /**
     * 获取数据大盘核心指标面板（总注册量、方案生成总数、画像比例）
     */
    Map<String, Object> getDashboardStats();

    /**
     * 获取大模型近7天高保真 Token 消耗统计折线走势
     */
    Map<String, Object> getTokenTrend();
}