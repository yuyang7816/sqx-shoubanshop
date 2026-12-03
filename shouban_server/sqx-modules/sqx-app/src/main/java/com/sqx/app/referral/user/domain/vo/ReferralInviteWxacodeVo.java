package com.sqx.app.referral.user.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ReferralInviteWxacodeVo {

    @Schema(description = "小程序码图片，data:image/png;base64 格式")
    private String imageBase64;
}
