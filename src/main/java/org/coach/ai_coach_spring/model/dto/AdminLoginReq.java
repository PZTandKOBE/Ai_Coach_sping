package org.coach.ai_coach_spring.model.dto;

import lombok.Data;

@Data
public class AdminLoginReq {
    private String username;
    private String password;
}