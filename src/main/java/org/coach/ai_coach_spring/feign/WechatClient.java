package org.coach.ai_coach_spring.feign;

import org.coach.ai_coach_spring.feign.dto.WechatAuthResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "wechat-api", url = "https://api.weixin.qq.com")
public interface WechatClient {

    /**
     * 向微信服务器换取 OpenID
     */
    @GetMapping("/sns/jscode2session")
    WechatAuthResponse authCode2Session(
            @RequestParam("appid") String appid,
            @RequestParam("secret") String secret,
            @RequestParam("js_code") String jsCode,
            @RequestParam("grant_type") String grantType
    );
}