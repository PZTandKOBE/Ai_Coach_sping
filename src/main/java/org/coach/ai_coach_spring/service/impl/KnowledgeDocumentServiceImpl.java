package org.coach.ai_coach_spring.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.coach.ai_coach_spring.feign.AiCoachClient;
import org.coach.ai_coach_spring.feign.dto.UploadResponse;
import org.coach.ai_coach_spring.mapper.KnowledgeDocumentMapper;
import org.coach.ai_coach_spring.model.entity.KnowledgeDocument;
import org.coach.ai_coach_spring.service.KnowledgeDocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

        String fileType = "UNKNOWN";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileType = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toUpperCase();
        }
        doc.setFileType(fileType);
        doc.setStatus("PENDING");
        doc.setCreateTime(LocalDateTime.now());
        doc.setUpdateTime(LocalDateTime.now());
        documentMapper.insert(doc);

        try {
            // 2. 将文件流通过 Feign 转发给 Python 后端
            UploadResponse pythonResponse = aiCoachClient.uploadKnowledgeDocument(file, doc.getId());

            // 3. 根据 Python 的响应更新 MySQL 状态
            if ("success".equalsIgnoreCase(pythonResponse.getStatus())) {
                doc.setStatus("SUCCESS");
                doc.setChunkCount(pythonResponse.getChunks_created());
                doc.setTimeCostMs(pythonResponse.getTime_cost_ms());
            } else {
                doc.setStatus("FAILED");
            }
        } catch (Exception e) {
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDocumentAndVector(Long id) {
        KnowledgeDocument doc = documentMapper.selectById(id);
        if (doc == null) {
            throw new RuntimeException("文档记录不存在");
        }

        // 1. 优先物理清空本地 MySQL 元数据
        documentMapper.deleteById(id);

        try {
            // 2. 联动通过 OpenFeign 内部接口远程通知 FastAPI 彻底清空 FAISS 中对应的文本向量切片
            aiCoachClient.deleteVectorDocument(id);
        } catch (Exception e) {
            // 容错处理：记录异常，防止 Python 服务短暂波动引发 Spring Boot 本地数据库事务回滚
            System.err.println("警告: MySQL 元数据已擦除，但向 Python 发送清理底层向量库指令失败: " + e.getMessage());
        }
    }
}