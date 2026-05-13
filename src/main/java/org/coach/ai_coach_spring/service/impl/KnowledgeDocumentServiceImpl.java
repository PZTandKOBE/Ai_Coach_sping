package org.coach.ai_coach_spring.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.coach.ai_coach_spring.feign.AiCoachClient;
import org.coach.ai_coach_spring.feign.dto.UploadResponse;
import org.coach.ai_coach_spring.mapper.KnowledgeDocumentMapper;
import org.coach.ai_coach_spring.model.entity.KnowledgeDocument;
import org.coach.ai_coach_spring.service.KnowledgeDocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class KnowledgeDocumentServiceImpl implements KnowledgeDocumentService {

    @Autowired
    private KnowledgeDocumentMapper documentMapper;

    @Autowired
    private AiCoachClient aiCoachClient;

    @Override
    public KnowledgeDocument uploadAndParseDocument(MultipartFile file) {
        // 1. 初始化一条记录存入 MySQL，状态设为 PENDING
        KnowledgeDocument doc = new KnowledgeDocument();
        String originalFilename = file.getOriginalFilename();
        doc.setFileName(originalFilename);

        // 简单提取文件后缀作为类型
        String fileType = "UNKNOWN";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileType = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toUpperCase();
        }
        doc.setFileType(fileType);
        doc.setStatus("PENDING");
        doc.setCreateTime(LocalDateTime.now());
        doc.setUpdateTime(LocalDateTime.now());
        documentMapper.insert(doc); // 获取到了带 ID 的对象

        try {
            // 2. 将文件流通过 Feign 转发给 Python 后端
            UploadResponse pythonResponse = aiCoachClient.uploadKnowledgeDocument(file);

            // 3. 根据 Python 的响应更新 MySQL 状态
            if ("success".equalsIgnoreCase(pythonResponse.getStatus())) {
                doc.setStatus("SUCCESS");
                doc.setChunkCount(pythonResponse.getChunks_created());
                doc.setTimeCostMs(pythonResponse.getTime_cost_ms());
            } else {
                doc.setStatus("FAILED");
            }
        } catch (Exception e) {
            // 如果 Feign 调用超时或报错，将状态置为 FAILED
            doc.setStatus("FAILED");
            System.err.println("调用 Python 解析文档失败: " + e.getMessage());
        }

        doc.setUpdateTime(LocalDateTime.now());
        documentMapper.updateById(doc);
        return doc;
    }

    @Override
    public List<KnowledgeDocument> getDocumentList() {
        LambdaQueryWrapper<KnowledgeDocument> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(KnowledgeDocument::getCreateTime);
        return documentMapper.selectList(queryWrapper);
    }
}