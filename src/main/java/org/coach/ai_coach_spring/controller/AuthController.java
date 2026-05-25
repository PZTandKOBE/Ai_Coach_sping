package org.coach.ai_coach_spring.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.coach.ai_coach_spring.common.api.Result;
import org.coach.ai_coach_spring.feign.WechatClient;
import org.coach.ai_coach_spring.feign.dto.WechatAuthResponse;
import org.coach.ai_coach_spring.model.dto.AdminLoginReq;
import org.coach.ai_coach_spring.model.dto.WechatLoginReq;
import org.coach.ai_coach_spring.security.utils.JwtUtils;
import org.coach.ai_coach_spring.service.SysAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private SysAdminService sysAdminService;

    @Autowired
    private WechatClient wechatClient;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Value("${wx.miniapp.appid}")
    private String appid;

    @Value("${wx.miniapp.secret}")
    private String secret;

    /**
     * B 端管理员登录
     */
    @PostMapping("/login/admin")
    public Result<Map<String, String>> adminLogin(@RequestBody AdminLoginReq req) {
        String token = sysAdminService.login(req);
        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        return Result.success("登录成功", data);
    }

    /**
     * C 端小程序登录 (微信真机调试)
     */
    @PostMapping("/login/wechat")
    public Result<Map<String, String>> wechatLogin(@RequestBody WechatLoginReq req) {
        // 1. 调用微信接口换取 OpenID
        WechatAuthResponse response = wechatClient.authCode2Session(
                appid, secret, req.getCode(), "authorization_code"
        );

        if (response.getErrcode() != null && response.getErrcode() != 0) {
            return Result.error("微信登录失败: " + response.getErrmsg());
        }

        String openid = response.getOpenid();

        // 2. 签发我们后端的 JWT Token (以 OpenID 作为 sub)
        String accessToken = jwtUtils.generateToken(openid);

        Map<String, String> data = new HashMap<>();
        data.put("accessToken", accessToken);
        data.put("openid", openid);

        return Result.success("微信登录成功", data);
    }

    /**
     * POST /api/v1/auth/logout/admin
     * 安全鉴权闭环：管理员主动安全退出，后端抓取 Token 注入 Redis 拦截黑名单
     */
    @PostMapping("/logout/admin")
    public Result<Void> adminLogout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            // 强制将退出的 Token 注入黑名单，设置最大 7 天过期释放内存空间
            redisTemplate.opsForValue().set("jwt:blacklist:" + token, "1", 7, TimeUnit.DAYS);
        }
        return Result.success("管理员安全登出成功", null);
    }
}