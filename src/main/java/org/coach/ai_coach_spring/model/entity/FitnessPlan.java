package org.coach.ai_coach_spring.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("fitness_plan")
public class FitnessPlan {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String userId;

    /**
     * 方案类型: workout: 训练, diet: 饮食
     */
    private String taskType;

    /**
     * AI 生成的方案原文(Markdown/JSON)
     */
    private String planContent;

    private LocalDateTime createTime;
}