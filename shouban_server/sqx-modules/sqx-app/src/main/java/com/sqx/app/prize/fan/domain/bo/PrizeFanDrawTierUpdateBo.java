package com.sqx.app.prize.fan.domain.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class PrizeFanDrawTierUpdateBo extends PrizeFanDrawTierSaveBo {
    @NotNull(message = "档位ID不能为空")
    private Long id;
}
