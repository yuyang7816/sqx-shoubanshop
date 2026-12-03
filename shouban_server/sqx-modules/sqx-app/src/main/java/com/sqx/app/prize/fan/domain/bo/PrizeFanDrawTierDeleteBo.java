package com.sqx.app.prize.fan.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PrizeFanDrawTierDeleteBo {
    @NotNull(message = "档位ID不能为空")
    private Long id;
}
