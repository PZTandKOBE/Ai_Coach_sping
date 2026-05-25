package org.coach.ai_coach_spring.controller;

import org.coach.ai_coach_spring.common.api.Result;
import org.coach.ai_coach_spring.model.entity.KnowledgeDocument;
import org.coach.ai_coach_spring.service.KnowledgeDocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/rag/documents")
public class AdminKnowledgeController {

    @Autowired
    private KnowledgeDocumentService knowledgeDocumentService;

    /**
     * GET /api/v1/admin/rag/documents
     * RAG知识库：管理端直接从 MySQL 刷新获取文档流水状态追踪列表
     */
    @GetMapping
    public Result<List<KnowledgeDocument>> getDocumentList() {
        List<KnowledgeDocument> documents = knowledgeDocumentService.getDocumentList();
        return Result.success(documents);
    }

    /**
     * POST /api/v1/admin/rag/documents/upload
     * RAG知识库：管理员上传知识库文献（PDF/TXT），触发本地 MySQL 存根创建，
     * 并通过 OpenFeign 声明式客户端同步转发给 Python 向量引擎进行切片与 FAISS 向量化入库
     */
    @PostMapping("/upload")
    public Result<KnowledgeDocument> uploadDocument(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error("上传的知识库文件不能为空，请选择有效的 PDF 或 TXT 文献");
        }

        try {
            // 调用服务层：内部包含 MySQL 元数据 PENDING 状态落盘 -> Feign 级联转发 Python -> 根据响应重写状态为 SUCCESS/FAILED
            KnowledgeDocument document = knowledgeDocumentService.uploadAndParseDocument(file);
            return Result.success("知识库文件上传并触发向量化流水线成功", document);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("中枢转发并解析知识库文档时发生系统异常: " + e.getMessage());
        }
    }

    /**
     * DELETE /api/v1/admin/rag/documents/{id}
     * RAG知识库：一键触发 MySQL 擦除与 Python 向量库同步级联清理
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteDocument(@PathVariable("id") Long id) {
        try {
            knowledgeDocumentService.deleteDocumentAndVector(id);
            return Result.success("知识库文档记录及底层向量空间级联清空成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("级联卸载知识库文档失败: " + e.getMessage());
        }
    }
}