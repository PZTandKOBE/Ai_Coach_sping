package org.coach.ai_coach_spring.controller;

import org.coach.ai_coach_spring.common.api.Result;
import org.coach.ai_coach_spring.model.entity.SysPrompt;
import org.coach.ai_coach_spring.service.SysPromptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/prompts")
public class SysPromptController {

    @Autowired
    private SysPromptService sysPromptService;

    @GetMapping("/active/{sceneCode}")
    public Result<SysPrompt> getActivePrompt(@PathVariable String sceneCode) {
        return Result.success(sysPromptService.getActivePrompt(sceneCode));
    }

    @GetMapping("/history/{sceneCode}")
    public Result<List<SysPrompt>> getPromptHistory(@PathVariable String sceneCode) {
        return Result.success(sysPromptService.getPromptHistory(sceneCode));
    }

    @PostMapping("/save")
    public Result<SysPrompt> saveNewVersion(@RequestBody SysPrompt prompt) {
        return Result.success("保存成功", sysPromptService.saveNewVersion(prompt));
    }

    @PostMapping("/set-active/{id}")
    public Result<Void> setActiveVersion(@PathVariable Long id, @RequestParam String sceneCode) {
        sysPromptService.setActiveVersion(id, sceneCode);
        return Result.success("切换版本成功", null);
    }
}