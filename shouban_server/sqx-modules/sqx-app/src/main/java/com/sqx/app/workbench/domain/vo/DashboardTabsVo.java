package com.sqx.app.workbench.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "仪表盘各 Tab 统计数据")
public class DashboardTabsVo {

    @Schema(description = "用户分析")
    private DashboardTabVo user;

    @Schema(description = "订单分析")
    private DashboardTabVo order;

    @Schema(description = "任务分析")
    private DashboardTabVo task;

    @Schema(description = "门店统计")
    private DashboardTabVo store;

    @Schema(description = "优惠券")
    private DashboardTabVo coupon;

    @Schema(description = "兑换统计")
    private DashboardTabVo exchange;

    @Schema(description = "待审核")
    private DashboardTabVo pending;
}
