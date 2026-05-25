package org.coach.ai_coach_spring.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.coach.ai_coach_spring.model.entity.CUser;

/**
 * C端用户基础账户 Mapper 接口
 */
@Mapper
public interface CUserMapper extends BaseMapper<CUser> {
}