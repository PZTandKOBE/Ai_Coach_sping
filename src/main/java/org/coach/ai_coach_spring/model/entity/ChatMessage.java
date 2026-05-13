package org.coach.ai_coach_spring.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("chat_message")
public class ChatMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String userId;

    /**
     * 会话 ID (同一批对话归为一组)
     */
    private String sessionId;

    /**
     * 角色: user (用户), assistant (AI)
     */
    private String role;

    /**
     * 对话内容
     */
    private String content;

    private LocalDateTime createTime;
}