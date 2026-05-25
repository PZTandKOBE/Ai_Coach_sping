package org.coach.ai_coach_spring.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.coach.ai_coach_spring.model.entity.FitnessPlan;
import org.coach.ai_coach_spring.model.vo.UserVO;

import java.util.List;

public interface AdminUserService {

    /**
     * 分页联查C端用户基本信息与身体画像
     */
    Page<UserVO> getUserPage(long current, long size);

    /**
     * 获取指定用户的历史健身/饮食方案生成记录
     */
    List<FitnessPlan> getUserPlans(String userId);
}