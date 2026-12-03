package com.sqx.app.prize.plus.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PrizePlusDrawTierDeleteBo {
    @NotNull(message = "档位ID不能为空")
    private Long id;
}
