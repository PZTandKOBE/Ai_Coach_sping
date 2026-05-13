package org.coach.ai_coach_spring.feign.dto;

import lombok.Data;

@Data
public class UploadResponse {
    private String status;
    private Integer chunks_created;
    private Integer time_cost_ms;
}