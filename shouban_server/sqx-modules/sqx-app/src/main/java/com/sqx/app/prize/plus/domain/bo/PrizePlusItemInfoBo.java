package com.sqx.app.prize.plus.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PrizePlusItemInfoBo {
    @NotNull(message = "奖品ID不能为空")
    private Long id;
}
