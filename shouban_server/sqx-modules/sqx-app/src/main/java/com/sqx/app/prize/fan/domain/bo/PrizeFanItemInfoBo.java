package com.sqx.app.prize.fan.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PrizeFanItemInfoBo {
    @NotNull(message = "奖品ID不能为空")
    private Long id;
}
