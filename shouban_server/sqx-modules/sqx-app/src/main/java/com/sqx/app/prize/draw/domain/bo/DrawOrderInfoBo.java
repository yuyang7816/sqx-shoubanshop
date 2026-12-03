package com.sqx.app.prize.draw.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class DrawOrderInfoBo {
    @NotNull(message = "订单ID不能为空")
    private Long id;
}
