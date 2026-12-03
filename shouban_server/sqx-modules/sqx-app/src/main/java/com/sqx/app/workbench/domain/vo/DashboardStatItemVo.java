package com.sqx.app.workbench.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "仪表盘统计项")
public class DashboardStatItemVo {

    @Schema(description = "指标名称")
    private String name;

    @Schema(description = "指标数值")
    private Long value;
}
