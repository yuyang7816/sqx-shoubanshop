package com.sqx.app.prize.plus.domain.bo;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class PrizePlusDrawTierUpdateBo {
    @NotNull(message = "档位ID不能为空")
    private Long id;
    @NotNull(message = "抽数不能为空")
    @Min(value = 1, message = "抽数至少为1")
    private Integer drawCount;
    @NotNull(message = "价格不能为空")
    private BigDecimal price;
    private Integer visible;
    private Integer sort;
}
