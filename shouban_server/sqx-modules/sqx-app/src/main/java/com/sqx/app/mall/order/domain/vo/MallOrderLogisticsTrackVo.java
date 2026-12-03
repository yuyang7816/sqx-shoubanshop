package com.sqx.app.mall.order.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class MallOrderLogisticsTrackVo {

    @Schema(description = "轨迹时间")
    private String time;

    @Schema(description = "轨迹描述")
    private String content;
}
