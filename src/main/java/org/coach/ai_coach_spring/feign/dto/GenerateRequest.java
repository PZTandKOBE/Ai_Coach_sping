package org.coach.ai_coach_spring.feign.dto;

import lombok.Data;

/**
 * 对应 Python 接口的 GenerateRequest 请求体
 */
@Data
public class GenerateRequest {
    /**
     * 用户唯一标识
     */
    private String user_id;

    /**
     * 任务类型: workout (训练) / diet (饮食)
     */
    private String task_type;

    /**
     * 用户的身体画像数据
     */
    private UserProfile profile_data;
}