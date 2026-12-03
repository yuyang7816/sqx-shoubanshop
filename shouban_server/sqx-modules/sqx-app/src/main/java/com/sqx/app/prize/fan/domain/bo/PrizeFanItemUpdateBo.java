package com.sqx.app.prize.fan.domain.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class PrizeFanItemUpdateBo extends PrizeFanItemSaveBo {
    @NotNull(message = "奖品ID不能为空")
    private Long id;
}
