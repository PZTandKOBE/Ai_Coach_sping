package org.coach.ai_coach_spring.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletResponse;
import org.coach.ai_coach_spring.common.api.Result;
import org.coach.ai_coach_spring.model.dto.PlanGenerateReq;
import org.coach.ai_coach_spring.model.entity.FitnessPlan;
import org.coach.ai_coach_spring.service.FitnessPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1/plans")
public class FitnessPlanController {

    @Autowired
    private FitnessPlanService fitnessPlanService;

    /**
     * 辅助工具方法：安全抓取当前登录的小程序用户的唯一 OpenID 标识
     */
    private String getCurrentUserId() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    /**
     * POST /api/v1/plans/generate
     * C端小程序核心链路：调用此端点建立持久化 SSE 管道，实时享受打字机输出健身/饮食闭环规划
     * 注意：因为返回的是文本事件响应流，所以 produces 必须声明为 text/event-stream
     */
    @PostMapping(value = "/generate", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter generateCoachPlan(@RequestBody PlanGenerateReq req, HttpServletResponse response) {
        // 显式声明给 HTTP 头部，防止部分网关中间件强制加缓存导致流式打字机效果卡顿
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("Connection", "keep-alive");
        response.setHeader("X-Accel-Buffering", "no"); // 强力攻克 Nginx 缓冲区卡流技术屏障

        String userId = getCurrentUserId();
        return fitnessPlanService.generatePlanStream(userId, req.getType());
    }

    /**
     * GET /api/v1/plans/history
     * C端小程序：供用户随时分页查阅、检索以往由 AI 生成的各种周期方案历史快照
     */
    @GetMapping("/history")
    public Result<Page<FitnessPlan>> getUserPlanHistory(
            @RequestParam(value = "current", defaultValue = "1") long current,
            @RequestParam(value = "size", defaultValue = "5") long size) {
        String userId = getCurrentUserId();
        Page<FitnessPlan> historyPage = fitnessPlanService.getUserPlanHistoryPage(userId, current, size);
        return Result.success(historyPage);
    }
}