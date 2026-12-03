package com.sqx.app.mall.order.refund.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class MallRefundInfoBo {

    @NotNull(message = "售后 ID 不能为空")
    @Schema(description = "售后 ID")
    private Long id;
}
