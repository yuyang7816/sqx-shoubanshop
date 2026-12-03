package com.sqx.app.prize.draw.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class DrawOrderAdminInfoBo {

    @NotNull(message = "订单id不能为空")
    private Long id;
}
