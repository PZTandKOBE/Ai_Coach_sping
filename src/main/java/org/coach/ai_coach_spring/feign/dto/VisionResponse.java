package org.coach.ai_coach_spring.feign.dto;

import lombok.Data;

@Data
public class VisionResponse {
    /**
     * 识别出的食物名称
     */
    private String food_name;

    /**
     * 估算重量(克)
     */
    private Integer estimated_weight_g;

    /**
     * 估算热量(千卡)
     */
    private Integer calories_kcal;

    /**
     * 蛋白质含量(克)
     */
    private Double protein_g;
}