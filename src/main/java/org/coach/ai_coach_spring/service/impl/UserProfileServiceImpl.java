package org.coach.ai_coach_spring.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.coach.ai_coach_spring.mapper.UserProfileMapper;
import org.coach.ai_coach_spring.model.dto.UserProfileReq;
import org.coach.ai_coach_spring.model.entity.UserProfile;
import org.coach.ai_coach_spring.service.UserProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public UserProfile getUserProfile(String userId) {
        LambdaQueryWrapper<UserProfile> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserProfile::getUserId, userId);
        return userProfileMapper.selectOne(queryWrapper);
    }

    @Override
    public UserProfile updateUserProfile(String userId, UserProfileReq req) {
        UserProfile profile = getUserProfile(userId);
        boolean isNew = false;

        if (profile == null) {
            profile = new UserProfile();
            profile.setUserId(userId);
            profile.setCreateTime(LocalDateTime.now());
            isNew = true;
        }

        profile.setAge(req.getAge());
        profile.setGender(req.getGender());
        profile.setHeightCm(req.getHeightCm());
        profile.setWeightKg(req.getWeightKg());
        profile.setGoal(req.getGoal());
        profile.setPreference(req.getPreference());
        profile.setUpdateTime(LocalDateTime.now());

        // 计算 TDEE (基于 Mifflin-St Jeor 公式，假设轻度活动系数 1.2)
        double tdee = 0.0;
        if ("男".equals(req.getGender())) {
            tdee = (10 * req.getWeightKg()) + (6.25 * req.getHeightCm()) - (5 * req.getAge()) + 5;
        } else {
            tdee = (10 * req.getWeightKg()) + (6.25 * req.getHeightCm()) - (5 * req.getAge()) - 161;
        }
        // 乘以 1.2 活动系数
        profile.setTdee(tdee * 1.2);

        if (isNew) {
            userProfileMapper.insert(profile);
        } else {
            userProfileMapper.updateById(profile);
        }

        // 核心：清除 Redis 画像缓存，确保 AI 服务下次能拉取到最新数据
        redisTemplate.delete("user:profile:" + userId);

        return profile;
    }
}