package com.sqx.app.prize.fan.domain.bo;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class PrizeFanDrawTierSaveBo {
    @NotNull(message = "套系ID不能为空")
    private Long packId;
    /** 抽数，0 表示 ALL 档 */
    @NotNull(message = "抽数不能为空")
    @Min(value = 0, message = "抽数不能为负")
    private Integer drawCount;
    @NotNull(message = "价格不能为空")
    private BigDecimal price;
    /** 0隐藏 1显示，默认显示 */
    private Integer visible;
    private Integer sort;
}
