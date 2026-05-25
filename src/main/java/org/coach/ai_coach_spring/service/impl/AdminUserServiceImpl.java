package org.coach.ai_coach_spring.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.coach.ai_coach_spring.mapper.CUserMapper;
import org.coach.ai_coach_spring.mapper.FitnessPlanMapper;
import org.coach.ai_coach_spring.mapper.UserProfileMapper;
import org.coach.ai_coach_spring.model.entity.CUser;
import org.coach.ai_coach_spring.model.entity.FitnessPlan;
import org.coach.ai_coach_spring.model.entity.UserProfile;
import org.coach.ai_coach_spring.model.vo.UserVO;
import org.coach.ai_coach_spring.service.AdminUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminUserServiceImpl implements AdminUserService {

    @Autowired
    private CUserMapper cUserMapper;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Autowired
    private FitnessPlanMapper fitnessPlanMapper;

    @Override
    public Page<UserVO> getUserPage(long current, long size) {
        // 1. 分页查询 c_user 基础账户表
        Page<CUser> cUserPage = new Page<>(current, size);
        Page<CUser> selectPage = cUserMapper.selectPage(cUserPage, new LambdaQueryWrapper<CUser>().orderByDesc(CUser::getCreateTime));

        Page<UserVO> resultPage = new Page<>(current, size);
        resultPage.setTotal(selectPage.getTotal());

        List<CUser> records = selectPage.getRecords();
        if (records == null || records.isEmpty()) {
            resultPage.setRecords(new ArrayList<>());
            return resultPage;
        }

        // 2. 收集当前页全部 userId 用于批量联查，消除 N+1 查询痛点
        List<String> userIds = records.stream().map(CUser::getUserId).collect(Collectors.toList());

        // 3. 批量拉取对应的详细身体数据
        List<UserProfile> profiles = userProfileMapper.selectList(new LambdaQueryWrapper<UserProfile>().in(UserProfile::getUserId, userIds));
        Map<String, UserProfile> profileMap = profiles.stream().collect(Collectors.toMap(UserProfile::getUserId, p -> p, (p1, p2) -> p1));

        // 4. 双表高阶组装 VO
        List<UserVO> voList = records.stream().map(user -> {
            UserVO vo = new UserVO();
            vo.setId(user.getId());
            vo.setUserId(user.getUserId());
            vo.setNickname(user.getNickname());
            vo.setAvatarUrl(user.getAvatarUrl());
            vo.setStatus(user.getStatus());
            vo.setCreateTime(user.getCreateTime());
            vo.setUpdateTime(user.getUpdateTime());

            UserProfile profile = profileMap.get(user.getUserId());
            if (profile != null) {
                vo.setAge(profile.getAge());
                vo.setGender(profile.getGender());
                vo.setHeightCm(profile.getHeightCm());
                vo.setWeightKg(profile.getWeightKg());
                vo.setGoal(profile.getGoal());
                vo.setPreference(profile.getPreference());
                vo.setTdee(profile.getTdee());
            }
            return vo;
        }).collect(Collectors.toList());

        resultPage.setRecords(voList);
        return resultPage;
    }

    @Override
    public List<FitnessPlan> getUserPlans(String userId) {
        LambdaQueryWrapper<FitnessPlan> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FitnessPlan::getUserId, userId)
                .orderByDesc(FitnessPlan::getCreateTime);
        return fitnessPlanMapper.selectList(queryWrapper);
    }
}