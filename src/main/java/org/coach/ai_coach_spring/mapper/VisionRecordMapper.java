package org.coach.ai_coach_spring.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.coach.ai_coach_spring.model.entity.VisionRecord;

/**
 * 拍照热量识别历史记录 Mapper 接口
 */
@Mapper
public interface VisionRecordMapper extends BaseMapper<VisionRecord> {
}