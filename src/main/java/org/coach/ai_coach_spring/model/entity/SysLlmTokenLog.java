package org.coach.ai_coach_spring.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 大模型Token消耗日志监控表
 */
@Data
@TableName("sys_llm_token_log")
public class SysLlmTokenLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 触发大模型调模型的用户唯一标识
     */
    private String userId;

    /**
     * 任务场景类型 (workout_plan: 训练方案, diet_plan: 饮食方案, vision_calorie: 卡路里识别)
     */
    private String taskType;

    /**
     * 输入/提示词 消耗Token数
     */
    private Integer promptTokens;

    /**
     * 输出/模型生成 消耗Token数
     */
    private Integer completionTokens;

    /**
     * 单次调用总消耗Token数
     */
    private Integer totalTokens;

    /**
     * 调用日志记录时间
     */
    private LocalDateTime createTime;
}