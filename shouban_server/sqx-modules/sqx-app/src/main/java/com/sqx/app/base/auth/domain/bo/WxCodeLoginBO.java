package com.sqx.app.base.auth.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class WxCodeLoginBO {

    @NotBlank(message = "code不能为空")
    @Schema(description = "微信授权code")
    private String code;
}
