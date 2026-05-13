package org.coach.ai_coach_spring.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.coach.ai_coach_spring.mapper.SysPromptMapper;
import org.coach.ai_coach_spring.model.entity.SysPrompt;
import org.coach.ai_coach_spring.service.SysPromptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SysPromptServiceImpl implements SysPromptService {

    @Autowired
    private SysPromptMapper sysPromptMapper;

    @Override
    public SysPrompt getActivePrompt(String sceneCode) {
        LambdaQueryWrapper<SysPrompt> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPrompt::getSceneCode, sceneCode)
                .eq(SysPrompt::getIsActive, 1)
                .last("LIMIT 1");
        return sysPromptMapper.selectOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysPrompt saveNewVersion(SysPrompt prompt) {
        // 查找当前最大版本号
        LambdaQueryWrapper<SysPrompt> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPrompt::getSceneCode, prompt.getSceneCode())
                .orderByDesc(SysPrompt::getVersion)
                .last("LIMIT 1");
        SysPrompt latest = sysPromptMapper.selectOne(wrapper);

        prompt.setVersion(latest == null ? 1 : latest.getVersion() + 1);
        prompt.setIsActive(0); // 新建的默认不生效，需要手动切换
        prompt.setCreateTime(LocalDateTime.now());
        prompt.setUpdateTime(LocalDateTime.now());

        sysPromptMapper.insert(prompt);
        return prompt;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setActiveVersion(Long id, String sceneCode) {
        // 1. 先把该场景下所有的置为无效
        LambdaUpdateWrapper<SysPrompt> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SysPrompt::getSceneCode, sceneCode)
                .set(SysPrompt::getIsActive, 0);
        sysPromptMapper.update(null, updateWrapper);

        // 2. 将指定的 ID 置为生效
        SysPrompt target = new SysPrompt();
        target.setId(id);
        target.setIsActive(1);
        sysPromptMapper.updateById(target);
    }

    @Override
    public List<SysPrompt> getPromptHistory(String sceneCode) {
        LambdaQueryWrapper<SysPrompt> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPrompt::getSceneCode, sceneCode)
                .orderByDesc(SysPrompt::getVersion);
        return sysPromptMapper.selectList(wrapper);
    }
}