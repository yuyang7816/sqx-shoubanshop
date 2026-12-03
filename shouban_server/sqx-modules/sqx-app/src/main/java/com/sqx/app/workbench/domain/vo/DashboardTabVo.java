package com.sqx.app.workbench.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "仪表盘 Tab 统计")
public class DashboardTabVo {

    @Schema(description = "合计")
    private Long total;

    @Schema(description = "指标列表")
    private List<DashboardStatItemVo> list;
}
