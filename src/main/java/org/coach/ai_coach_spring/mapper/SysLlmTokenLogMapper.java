package org.coach.ai_coach_spring.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.coach.ai_coach_spring.model.entity.SysLlmTokenLog;

/**
 * 大模型Token消耗日志监控 Mapper 接口
 */
@Mapper
public interface SysLlmTokenLogMapper extends BaseMapper<SysLlmTokenLog> {
}