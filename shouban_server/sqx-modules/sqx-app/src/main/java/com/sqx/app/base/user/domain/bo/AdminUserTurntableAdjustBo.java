package com.sqx.app.base.user.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class AdminUserTurntableAdjustBo {

    @NotNull(message = "用户id不能为空")
    @Schema(description = "用户ID")
    private Long userId;

    @NotNull(message = "调整次数不能为空")
    @Schema(description = "调整转盘次数，正数增加、负数减少")
    private Integer delta;

    @NotNull(message = "转盘类型不能为空")
    @Min(value = 1, message = "转盘类型无效")
    @Max(value = 3, message = "转盘类型无效")
    @Schema(description = "转盘类型：1秋之 2超神 3每周")
    private Integer turntableType;

    @Schema(description = "备注")
    private String remark;
}
