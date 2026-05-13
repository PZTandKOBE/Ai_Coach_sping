package org.coach.ai_coach_spring.model.dto;

import lombok.Data;

@Data
public class UserProfileReq {
    private Integer age;
    private String gender;
    private Double heightCm;
    private Double weightKg;
    private String goal;
    private String preference;
}