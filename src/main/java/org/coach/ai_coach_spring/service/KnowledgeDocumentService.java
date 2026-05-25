package org.coach.ai_coach_spring.service;

import org.coach.ai_coach_spring.model.entity.KnowledgeDocument;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface KnowledgeDocumentService {
    /**
     * 上传文档并调度 Python 引擎解析
     */
    KnowledgeDocument uploadAndParseDocument(MultipartFile file);

    /**
     * 获取后台文档列表
     */
    List<KnowledgeDocument> getDocumentList();

    /**
     * 级联卸载：物理清除 MySQL 数据，并发送 OpenFeign 远程同步擦除 Python 底层向量
     */
    void deleteDocumentAndVector(Long id);
}