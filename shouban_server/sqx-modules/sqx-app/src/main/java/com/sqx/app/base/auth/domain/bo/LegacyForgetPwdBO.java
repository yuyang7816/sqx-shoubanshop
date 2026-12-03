package com.sqx.app.base.auth.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class LegacyForgetPwdBO {

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "验证码")
    private String msg;

    @Schema(description = "新密码")
    private String pwd;
}
