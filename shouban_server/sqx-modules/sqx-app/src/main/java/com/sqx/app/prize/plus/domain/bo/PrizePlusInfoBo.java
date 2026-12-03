package com.sqx.app.prize.plus.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PrizePlusInfoBo {
    @NotNull(message = "套系ID不能为空")
    private Long id;
}
