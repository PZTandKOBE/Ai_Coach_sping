package org.coach.ai_coach_spring.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 拍照热量识别历史记录表
 */
@Data
@TableName("vision_record")
public class VisionRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户唯一标识(微信OpenID)
     */
    private String userId;

    /**
     * 上传的食物图片完整URL
     */
    private String imageUrl;

    /**
     * 大模型视觉识别出的食物名称
     */
    private String foodName;

    /**
     * 估算重量(克)
     */
    private Integer estimatedWeightG;

    /**
     * 估算热量(千卡)
     */
    private Integer caloriesKcal;

    /**
     * 估算蛋白质含量(克)
     */
    private Double proteinG;

    /**
     * 识别记录生成时间
     */
    private LocalDateTime createTime;
}