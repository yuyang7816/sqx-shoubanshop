package com.sqx.app.coupon.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class CouponTemplateStatusBo {
    @Schema(description = "券模板ID")
    @NotNull(message = "券模板ID不能为空")
    private Long id;

    @Schema(description = "状态：0停用 1启用")
    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态只能为0或1")
    @Max(value = 1, message = "状态只能为0或1")
    private Integer status;
}
