package com.sqx.app.mall.order.refund.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class MallRefundAuditBo {

    @NotNull(message = "售后 ID 不能为空")
    @Schema(description = "售后 ID")
    private Long id;

    @NotNull(message = "审核结果不能为空")
    @Schema(description = "true 同意退款 false 拒绝")
    private Boolean pass;

    @Schema(description = "审核备注")
    private String auditRemark;
}
