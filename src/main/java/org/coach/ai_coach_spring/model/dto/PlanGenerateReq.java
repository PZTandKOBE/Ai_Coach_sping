package org.coach.ai_coach_spring.model.dto;

import lombok.Data;

/**
 * C端小程序触发方案生成的请求参数
 */
@Data
public class PlanGenerateReq {

    /**
     * 方案场景类型: workout (训练方案) / diet (饮食方案)
     */
    private String type;
}