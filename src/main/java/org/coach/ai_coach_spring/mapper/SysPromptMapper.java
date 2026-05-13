package org.coach.ai_coach_spring.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.coach.ai_coach_spring.model.entity.SysPrompt;

@Mapper
public interface SysPromptMapper extends BaseMapper<SysPrompt> {
}