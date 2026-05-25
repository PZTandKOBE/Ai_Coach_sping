package org.coach.ai_coach_spring.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * C端用户基础账户表
 */
@Data
@TableName("c_user")
public class CUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户唯一标识(如微信OpenID)
     */
    private String userId;

    /**
     * 用户微信昵称
     */
    private String nickname;

    /**
     * 用户头像网络路径
     */
    private String avatarUrl;

    /**
     * 账号状态：1正常，0禁用
     */
    private Integer status;

    /**
     * 用户注册/首次登录时间
     */
    private LocalDateTime createTime;

    /**
     * 账户更新时间
     */
    private LocalDateTime updateTime;
}