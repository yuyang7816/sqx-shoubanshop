package com.sqx.app.base.appConfig.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class NewbieGuideVo {

    @Schema(description = "攻略正文（富文本）")
    private String content;
}
