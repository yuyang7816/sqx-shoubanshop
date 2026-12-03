package com.sqx.app.home.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "首页发货须知")
public class HomeDeliveryNoticeVo {

    @Schema(description = "发货须知正文")
    private String content;
}
