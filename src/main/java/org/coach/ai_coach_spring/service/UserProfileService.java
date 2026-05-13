package org.coach.ai_coach_spring.service;

import org.coach.ai_coach_spring.model.dto.UserProfileReq;
import org.coach.ai_coach_spring.model.entity.UserProfile;

public interface UserProfileService {

    /**
     * 获取用户画像
     */
    UserProfile getUserProfile(String userId);

    /**
     * 更新或新增用户画像，并重新计算代谢、清理缓存
     */
    UserProfile updateUserProfile(String userId, UserProfileReq req);
}