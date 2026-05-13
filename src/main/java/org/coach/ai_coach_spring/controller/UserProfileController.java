package org.coach.ai_coach_spring.controller;

import org.coach.ai_coach_spring.common.api.Result;
import org.coach.ai_coach_spring.model.dto.UserProfileReq;
import org.coach.ai_coach_spring.model.entity.UserProfile;
import org.coach.ai_coach_spring.service.UserProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/user/profile")
public class UserProfileController {

    @Autowired
    private UserProfileService userProfileService;

    /**
     * 辅助方法：从 JWT 上下文中获取当前登录用户 ID
     */
    private String getCurrentUserId() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    @GetMapping("/info")
    public Result<UserProfile> getInfo() {
        String userId = getCurrentUserId();
        UserProfile profile = userProfileService.getUserProfile(userId);
        if (profile == null) {
            return Result.success("尚未配置身体数据", null);
        }
        return Result.success(profile);
    }

    @PostMapping("/update")
    public Result<UserProfile> updateInfo(@RequestBody UserProfileReq req) {
        String userId = getCurrentUserId();
        UserProfile updatedProfile = userProfileService.updateUserProfile(userId, req);
        return Result.success("数据更新成功", updatedProfile);
    }
}