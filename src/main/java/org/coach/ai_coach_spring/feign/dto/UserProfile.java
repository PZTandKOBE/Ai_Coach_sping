package org.coach.ai_coach_spring.feign.dto;

import lombok.Data;

/**
 * 专门用于 Feign 传输给 Python 的画像数据对象
 */
@Data
public class UserProfile {
    private Integer age;
    private String gender;
    private Double height_cm;
    private Double weight_kg;
    private String goal;
    private String preference;
}