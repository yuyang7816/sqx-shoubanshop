package com.sqx.app.prize.fan.domain.bo;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class PrizeFanPackSaveBo {
    @NotBlank(message = "套系名称不能为空")
    private String name;
    private String imageUrl;
    /** 箱数（创建时自动生成对应箱） */
    @Min(value = 1, message = "箱数至少为1")
    private Integer boxCount;
    @NotNull(message = "单抽价格不能为空")
    private BigDecimal priceSingle;
    /** ALL档解锁所需累计抽数，默认10 */
    private Integer allUnlockDraws;
}
