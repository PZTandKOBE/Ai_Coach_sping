package org.coach.ai_coach_spring.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_prompt")
public class SysPrompt {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 场景编码 (如: workout_plan, diet_plan, vision_calorie)
     */
    private String sceneCode;

    /**
     * 系统预设词
     */
    private String systemPrompt;

    /**
     * 用户提问模板
     */
    private String userTemplate;

    /**
     * 强制输出的 JSON 结构定义
     */
    private String jsonSchema;

    /**
     * 模型发散度参数
     */
    private Double temperature;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 是否为当前生效版本：1是，0否
     */
    private Integer isActive;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}