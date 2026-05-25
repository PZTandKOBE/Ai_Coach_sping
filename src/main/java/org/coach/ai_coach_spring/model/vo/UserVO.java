package org.coach.ai_coach_spring.model.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 后台管理C端用户画像综合视图对象
 */
@Data
public class UserVO {

    private Long id;

    /**
     * 用户唯一标识(微信OpenID)
     */
    private String userId;

    /**
     * 微信昵称
     */
    private String nickname;

    /**
     * 头像路径
     */
    private String avatarUrl;

    /**
     * 账号状态：1正常，0禁用
     */
    private Integer status;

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
     * 每日总消耗热量 (TDEE)
     */
    private Double tdee;

    /**
     * 注册时间
     */
    private LocalDateTime createTime;

    /**
     * 账户更新时间
     */
    private LocalDateTime updateTime;
}