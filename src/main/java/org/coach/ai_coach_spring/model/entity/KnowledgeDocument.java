package org.coach.ai_coach_spring.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("knowledge_document")
public class KnowledgeDocument {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 上传的文档名称
     */
    private String fileName;

    /**
     * 文档类型 (PDF, TXT)
     */
    private String fileType;

    /**
     * 存储路径
     */
    private String fileUrl;

    /**
     * 状态: PENDING(待处理), PARSING(解析中), SUCCESS(入库成功), FAILED(失败)
     */
    private String status;

    /**
     * 切片数量
     */
    private Integer chunkCount;

    /**
     * 解析耗时(毫秒)
     */
    private Integer timeCostMs;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}