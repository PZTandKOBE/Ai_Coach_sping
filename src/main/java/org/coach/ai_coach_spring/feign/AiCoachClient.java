package org.coach.ai_coach_spring.feign;

import org.coach.ai_coach_spring.feign.dto.GenerateRequest;
import org.coach.ai_coach_spring.feign.dto.UploadResponse;
import org.coach.ai_coach_spring.feign.dto.VisionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@FeignClient(name = "python-ai-client", url = "${python.api.url:http://localhost:8000}")
public interface AiCoachClient {

    /**
     * 1. 核心业务：调用 Python 的流式生成接口，生成健身/饮食方案
     */
    @PostMapping("/api/ai/v1/coach/generate/stream")
    String generateCoachPlan(@RequestBody GenerateRequest request);

    /**
     * 2. B端运营：将文件转发给 Python 进行 RAG 切片入库
     */
    @PostMapping(value = "/api/ai/v1/rag/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    UploadResponse uploadKnowledgeDocument(@RequestPart("file") MultipartFile file,@RequestParam("doc_id") Long docId);

    /**
     * 3. C端视觉：将食物照片转发给 Python 识别卡路里
     */
    @PostMapping(value = "/api/ai/v1/coach/vision/calories", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    VisionResponse recognizeCalories(@RequestPart("file") MultipartFile file);

    /**
     * 4. B端运营：通知 Python 后端删除底层对应的向量空间与切片数据
     */
    // Python 端的物理删除接口
    @DeleteMapping("/api/ai/v1/rag/vector/{docId}")
    void deleteVectorDocument(@PathVariable("docId") Long docId);


}