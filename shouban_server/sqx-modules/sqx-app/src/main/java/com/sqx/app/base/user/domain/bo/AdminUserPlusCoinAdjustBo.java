package com.sqx.app.base.user.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class AdminUserPlusCoinAdjustBo {

    @NotNull(message = "用户id不能为空")
    @Schema(description = "用户ID")
    private Long userId;

    @NotNull(message = "调整数量不能为空")
    @Schema(description = "调整 PLUS 币，正数增加、负数减少")
    private BigDecimal delta;

    @Schema(description = "备注")
    private String remark;
}
