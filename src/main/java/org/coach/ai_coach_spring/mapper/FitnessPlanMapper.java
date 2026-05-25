package org.coach.ai_coach_spring.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.coach.ai_coach_spring.model.entity.FitnessPlan;

/**
 * 健身方案历史表 Mapper 接口
 */
@Mapper
public interface FitnessPlanMapper extends BaseMapper<FitnessPlan> {
}