package org.coach.ai_coach_spring.service;

import org.coach.ai_coach_spring.model.dto.AdminLoginReq;

public interface SysAdminService {
    /**
     * 管理员登录，成功则返回 JWT Token
     */
    String login(AdminLoginReq req);
}