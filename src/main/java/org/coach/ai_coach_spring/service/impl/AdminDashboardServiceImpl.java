package org.coach.ai_coach_spring.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.coach.ai_coach_spring.mapper.CUserMapper;
import org.coach.ai_coach_spring.mapper.FitnessPlanMapper;
import org.coach.ai_coach_spring.mapper.SysLlmTokenLogMapper;
import org.coach.ai_coach_spring.mapper.UserProfileMapper;
import org.coach.ai_coach_spring.model.entity.SysLlmTokenLog;
import org.coach.ai_coach_spring.model.entity.UserProfile;
import org.coach.ai_coach_spring.service.AdminDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminDashboardServiceImpl implements AdminDashboardService {

    @Autowired
    private CUserMapper cUserMapper;

    @Autowired
    private FitnessPlanMapper fitnessPlanMapper;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Autowired
    private SysLlmTokenLogMapper sysLlmTokenLogMapper;

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // 1. 全站注册用户总数
        Long totalUsers = cUserMapper.selectCount(null);
        stats.put("totalUsers", totalUsers);

        // 2. 方案生成总频次
        Long totalPlans = fitnessPlanMapper.selectCount(null);
        stats.put("totalPlans", totalPlans);

        // 3. ECharts 饼图：用户健身训练目标画像比例
        List<UserProfile> profiles = userProfileMapper.selectList(
                new LambdaQueryWrapper<UserProfile>().select(UserProfile::getGoal)
        );

        Map<String, Long> goalCountMap = profiles.stream()
                .filter(p -> p.getGoal() != null && !p.getGoal().trim().isEmpty())
                .collect(Collectors.groupingBy(UserProfile::getGoal, Collectors.counting()));

        List<Map<String, Object>> goalDistribution = new ArrayList<>();
        goalCountMap.forEach((goal, count) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", goal);
            item.put("value", count);
            goalDistribution.add(item);
        });
        stats.put("goalDistribution", goalDistribution);

        return stats;
    }

    @Override
    public Map<String, Object> getTokenTrend() {
        Map<String, Object> trendData = new HashMap<>();

        // 1. 动态生成最近7天的横坐标日期集合 (格式化为 MM-dd)，保证空数据天数平滑填充 0
        List<String> dates = new ArrayList<>();
        List<LocalDate> localDates = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            localDates.add(date);
            dates.add(date.format(formatter));
        }
        trendData.put("xAxis", dates);

        // 2. 批量拉取 7 天内的 Token 全量流水
        LocalDateTime sevenDaysAgoStart = LocalDate.now().minusDays(6).atStartOfDay();
        List<SysLlmTokenLog> logs = sysLlmTokenLogMapper.selectList(
                new LambdaQueryWrapper<SysLlmTokenLog>()
                        .ge(SysLlmTokenLog::getCreateTime, sevenDaysAgoStart)
        );

        // 3. 规避复杂的多数据库方言时间函数转换，在 Java 内存中完成高精准按天聚合
        List<Integer> tokenValues = new ArrayList<>();
        for (LocalDate targetDate : localDates) {
            int dayTotalTokens = logs.stream()
                    .filter(log -> log.getCreateTime().toLocalDate().equals(targetDate))
                    .mapToInt(SysLlmTokenLog::getTotalTokens)
                    .sum();
            tokenValues.add(dayTotalTokens);
        }
        trendData.put("seriesData", tokenValues);

        return trendData;
    }
}