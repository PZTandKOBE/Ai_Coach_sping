package org.coach.ai_coach_spring.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.coach.ai_coach_spring.model.entity.FitnessPlan;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface FitnessPlanService {

    /**
     * 核心调度：聚合用户画像，通过高阶非阻塞响应流对接 Python 引擎，实现 SSE 流式双向中转
     * 并在流式结束后，触发异步线程进行数据落盘及 Token 日志审计
     */
    SseEmitter generatePlanStream(String userId, String taskType);

    /**
     * C端小程序：分页查询当前登录用户专属的方案生成历史记录列表
     */
    Page<FitnessPlan> getUserPlanHistoryPage(String userId, long current, long size);
}