package com.sqx.app.mall.order.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class MallOrderLogisticsVo {

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "物流公司")
    private String expressCompany;

    @Schema(description = "物流单号")
    private String expressNo;

    @Schema(description = "物流状态描述")
    private String statusText;

    @Schema(description = "是否已签收")
    private Boolean signed;

    @Schema(description = "是否来自第三方物流查询")
    private Boolean thirdPartyQuery;

    @Schema(description = "物流查询提示（未配置或查询失败时展示）")
    private String queryTip;

    @Schema(description = "轨迹列表（时间倒序）")
    private List<MallOrderLogisticsTrackVo> tracks;
}
