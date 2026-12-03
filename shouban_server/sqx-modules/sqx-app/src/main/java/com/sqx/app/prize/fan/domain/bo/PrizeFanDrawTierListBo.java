package com.sqx.app.prize.fan.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PrizeFanDrawTierListBo {
    @NotNull(message = "套系ID不能为空")
    private Long packId;
}
