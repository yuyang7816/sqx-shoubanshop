package com.sqx.app.prize.fan.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PrizeFanBoxEnabledBo {
    @NotNull(message = "箱ID不能为空")
    private Long boxId;
    /** 0禁用 1启用 */
    @NotNull(message = "启用状态不能为空")
    private Integer enabled;
}
