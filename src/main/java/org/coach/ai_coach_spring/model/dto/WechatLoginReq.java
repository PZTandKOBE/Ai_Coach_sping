package org.coach.ai_coach_spring.model.dto;

import lombok.Data;

@Data
public class WechatLoginReq {
    /**
     * 小程序通过 wx.login 获取的临时凭证
     */
    private String code;
}