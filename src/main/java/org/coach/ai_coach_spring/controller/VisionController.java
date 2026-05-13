package org.coach.ai_coach_spring.controller;

import org.coach.ai_coach_spring.common.api.Result;
import org.coach.ai_coach_spring.feign.AiCoachClient;
import org.coach.ai_coach_spring.feign.dto.VisionResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/vision")
public class VisionController {

    @Autowired
    private AiCoachClient aiCoachClient;

    @PostMapping("/calories")
    public Result<VisionResponse> recognizeCalories(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请上传需要识别的食物照片");
        }

        try {
            // 直接透传给 Python 视觉大模型
            VisionResponse response = aiCoachClient.recognizeCalories(file);
            return Result.success("识别成功", response);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("图像识别服务繁忙，请稍后再试");
        }
    }
}