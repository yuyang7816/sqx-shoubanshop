package com.sqx.app.mall.order.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class MallOrderIdBo {
    @NotNull(message = "订单ID不能为空")
    private Long id;
}
