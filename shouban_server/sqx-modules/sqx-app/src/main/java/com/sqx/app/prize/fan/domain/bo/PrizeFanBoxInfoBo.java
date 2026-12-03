package com.sqx.app.prize.fan.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PrizeFanBoxInfoBo {
    @NotNull(message = "箱ID不能为空")
    private Long boxId;
}
