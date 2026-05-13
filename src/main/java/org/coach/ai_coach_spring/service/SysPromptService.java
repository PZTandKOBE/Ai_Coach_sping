package org.coach.ai_coach_spring.service;

import org.coach.ai_coach_spring.model.entity.SysPrompt;
import java.util.List;

public interface SysPromptService {
    /**
     * 获取指定场景当前生效的 Prompt
     */
    SysPrompt getActivePrompt(String sceneCode);

    /**
     * 保存新的 Prompt 版本
     */
    SysPrompt saveNewVersion(SysPrompt prompt);

    /**
     * 设为生效版本
     */
    void setActiveVersion(Long id, String sceneCode);

    /**
     * 获取某个场景的所有历史版本
     */
    List<SysPrompt> getPromptHistory(String sceneCode);
}