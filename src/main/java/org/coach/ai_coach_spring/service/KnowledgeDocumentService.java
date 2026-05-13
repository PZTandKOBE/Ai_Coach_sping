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
}