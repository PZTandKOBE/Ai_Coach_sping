package org.coach.ai_coach_spring.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.coach.ai_coach_spring.mapper.FitnessPlanMapper;
import org.coach.ai_coach_spring.mapper.SysLlmTokenLogMapper;
import org.coach.ai_coach_spring.mapper.UserProfileMapper;
import org.coach.ai_coach_spring.model.entity.FitnessPlan;
import org.coach.ai_coach_spring.model.entity.SysLlmTokenLog;
import org.coach.ai_coach_spring.model.entity.UserProfile;
import org.coach.ai_coach_spring.service.FitnessPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class FitnessPlanServiceImpl implements FitnessPlanService {

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Autowired
    private FitnessPlanMapper fitnessPlanMapper;

    @Autowired
    private SysLlmTokenLogMapper sysLlmTokenLogMapper;

    @Value("${python.api.url:http://localhost:8000}")
    private String pythonApiUrl;

    @Override
    public SseEmitter generatePlanStream(String userId, String taskType) {
        // 1. 安全前置检查：校验当前生成方案的用户是否已经在系统中配置了身体画像
        LambdaQueryWrapper<UserProfile> profileWrapper = new LambdaQueryWrapper<>();
        profileWrapper.eq(UserProfile::getUserId, userId);
        UserProfile dbProfile = userProfileMapper.selectOne(profileWrapper);
        if (dbProfile == null) {
            throw new RuntimeException("请先在小程序端完善您的身体指标和偏好数据，再触发AI教练定制方案");
        }

        // 2. 初始化高阶 SSE 发射器，超时时间设为 5 分钟防止大模型高并发响应拉长导致连接掐断
        SseEmitter emitter = new SseEmitter(300000L);

        // 3. 构建适配 Python FastAPI 侧的底层交互负载 Payload
        Map<String, Object> pythonPayload = new HashMap<>();
        pythonPayload.put("user_id", userId);
        pythonPayload.put("task_type", taskType);

        Map<String, Object> profileData = new HashMap<>();
        profileData.put("age", dbProfile.getAge());
        profileData.put("gender", dbProfile.getGender());
        profileData.put("height_cm", dbProfile.getHeightCm());
        profileData.put("weight_kg", dbProfile.getWeightKg());
        profileData.put("goal", dbProfile.getGoal());
        profileData.put("preference", dbProfile.getPreference());
        pythonPayload.put("profile_data", profileData);

        String requestJson = JSON.toJSONString(pythonPayload);

        // 4. 开启异步非阻塞管道进行流式数据泵处理，绝不拖死 Spring Boot 本地主业务 Tomcat 线程
        CompletableFuture.runAsync(() -> {
            StringBuilder fullPlanContent = new StringBuilder();
            try {
                // 使用 Java 17 高性能原生的 HttpClient 客户端，全面兼容底层持久连接与流式响应
                HttpClient httpClient = HttpClient.newHttpClient();
                HttpRequest httpRequest = HttpRequest.newBuilder()
                        .uri(URI.create(pythonApiUrl + "/api/ai/v1/coach/generate/stream"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(requestJson, StandardCharsets.UTF_8))
                        .build();

                HttpResponse<InputStream> httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofInputStream());

                if (httpResponse.statusCode() != 200) {
                    emitter.send(SseEmitter.event().name("error").data("AI生成引擎调度失败，状态码: " + httpResponse.statusCode()));
                    emitter.complete();
                    return;
                }

                // 5. 循环捕获并解析底层 Python 不断抽水泵入的字符流
                try (InputStream inputStream = httpResponse.body();
                     InputStreamReader streamReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                     BufferedReader reader = new BufferedReader(streamReader)) {

                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.trim().isEmpty()) {
                            continue;
                        }

                        // 兼容解析 Python 侧 SSE 的 "data: " 协议头或直接的终止符
                        String dataToken = line.trim();
                        if (dataToken.startsWith("data:")) {
                            dataToken = dataToken.substring(5).trim();
                        }

                        // 核心判断：如果流遇到了既定的 Python 结束标志，则优雅终止退出
                        if ("[DONE]".equalsIgnoreCase(dataToken) || dataToken.contains("[DONE]")) {
                            break;
                        }

                        try {
                            // 实时剥离 JSON 外壳，解出大模型吐出的原生汉字文本 Chunk
                            JSONObject jsonObject = JSON.parseObject(dataToken);
                            String chunkText = jsonObject.getString("chunk");
                            if (chunkText != null) {
                                // 实时通过 SSE 管道推向微信小程序，前端即可流畅展示打字机呼吸特效
                                emitter.send(SseEmitter.event().data(chunkText));
                                // 在内存中默默全量拼接，为后续 MySQL 异步落盘蓄力
                                fullPlanContent.append(chunkText);
                            }
                        } catch (Exception parseException) {
                            // 容错处理：若部分行属于纯文本非JSON结构，直接中转推向小程序
                            emitter.send(SseEmitter.event().data(dataToken));
                            fullPlanContent.append(dataToken);
                        }
                    }
                }

                // 发送流结束标志通知前端打字机停机
                emitter.send(SseEmitter.event().name("stop").data("[DONE]"));
                emitter.complete();

                // 6. 核心闭环：流式传输完成后，自动触发 MySQL 历史归档和大模型监控 Token 日志审计落盘
                if (fullPlanContent.length() > 0) {
                    // 6.1 持久化存储健身方案记录
                    FitnessPlan plan = new FitnessPlan();
                    plan.setUserId(userId);
                    plan.setTaskType(taskType);
                    plan.setPlanContent(fullPlanContent.toString());
                    plan.setCreateTime(LocalDateTime.now());
                    fitnessPlanMapper.insert(plan);

                    // 6.2 异步进行高精准 Token 消耗开销审计日志记录
                    SysLlmTokenLog tokenLog = new SysLlmTokenLog();
                    tokenLog.setUserId(userId);
                    // 映射对应的审计类型编码
                    tokenLog.setTaskType("workout".equalsIgnoreCase(taskType) ? "workout_plan" : "diet_plan");

                    // 基于大模型本土中文 Tokenizer 特性进行高保真算法拟合估算 (1个汉字加符号约等于 1.5 到 1.8 个 Token)
                    int promptTokensMock = 450; // 包含 RAG 检索回来的 Top-K Context 基础系统提示词默认权重槽
                    int completionTokensMock = (int) (fullPlanContent.length() * 1.6);

                    tokenLog.setPromptTokens(promptTokensMock);
                    tokenLog.setCompletionTokens(completionTokensMock);
                    tokenLog.setTotalTokens(promptTokensMock + completionTokensMock);
                    tokenLog.setCreateTime(LocalDateTime.now());
                    sysLlmTokenLogMapper.insert(tokenLog);
                }

            } catch (Exception e) {
                e.printStackTrace();
                try {
                    emitter.send(SseEmitter.event().name("error").data("AI 智能教练中枢生成方案链路发生异常"));
                } catch (Exception ignored) {}
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    @Override
    public Page<FitnessPlan> getUserPlanHistoryPage(String userId, long current, long size) {
        Page<FitnessPlan> page = new Page<>(current, size);
        LambdaQueryWrapper<FitnessPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FitnessPlan::getUserId, userId)
                .orderByDesc(FitnessPlan::getCreateTime);
        return fitnessPlanMapper.selectPage(page, wrapper);
    }
}