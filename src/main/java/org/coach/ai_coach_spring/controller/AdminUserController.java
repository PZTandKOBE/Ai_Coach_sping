package org.coach.ai_coach_spring.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.coach.ai_coach_spring.common.api.Result;
import org.coach.ai_coach_spring.model.entity.FitnessPlan;
import org.coach.ai_coach_spring.model.vo.UserVO;
import org.coach.ai_coach_spring.service.AdminUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminUserController {

    @Autowired
    private AdminUserService adminUserService;

    /**
     * GET /api/v1/admin/users/page
     * 管理端：分页查询C端用户及关联画像指标
     */
    @GetMapping("/page")
    public Result<Page<UserVO>> getUserPage(
            @RequestParam(value = "current", defaultValue = "1") long current,
            @RequestParam(value = "size", defaultValue = "10") long size) {
        Page<UserVO> userPage = adminUserService.getUserPage(current, size);
        return Result.success(userPage);
    }

    /**
     * GET /api/v1/admin/users/{userId}/plans
     * 管理端：追踪并获取某一特定用户的全部AI方案历史生成记录
     */
    @GetMapping("/{userId}/plans")
    public Result<List<FitnessPlan>> getUserPlans(@PathVariable("userId") String userId) {
        List<FitnessPlan> plans = adminUserService.getUserPlans(userId);
        return Result.success(plans);
    }
}