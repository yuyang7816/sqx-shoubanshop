package com.sqx.app.base.auth.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class OaOAuthLoginBO {

    @Schema(description = "公众号OAuth code")
    private String code;

    @Schema(description = "OAuth state")
    private String state;
}
