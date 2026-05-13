package org.coach.ai_coach_spring.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_profile")
public class UserProfile {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户唯一标识(如微信OpenID)
     */
    private String userId;

    private Integer age;

    private String gender;

    private Double heightCm;

    private Double weightKg;

    /**
     * 训练目标
     */
    private String goal;

    /**
     * 饮食/训练偏好
     */
    private String preference;

    /**
     * 每日总消耗热量
     */
    private Double tdee;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}