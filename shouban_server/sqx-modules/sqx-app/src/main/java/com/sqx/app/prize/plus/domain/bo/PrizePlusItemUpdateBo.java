package com.sqx.app.prize.plus.domain.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class PrizePlusItemUpdateBo extends PrizePlusItemSaveBo {
    @NotNull(message = "奖品ID不能为空")
    private Long id;
}
