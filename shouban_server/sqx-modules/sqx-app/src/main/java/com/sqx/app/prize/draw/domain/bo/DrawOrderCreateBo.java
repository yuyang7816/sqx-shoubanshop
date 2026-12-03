package com.sqx.app.prize.draw.domain.bo;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class DrawOrderCreateBo {
    @NotNull(message = "抽奖类型不能为空")
    private Integer drawType;
    @NotNull(message = "套系ID不能为空")
    private Long packId;
    private Long boxId;
    @NotNull(message = "抽数不能为空")
    @Min(value = 1, message = "抽数至少为1")
    private Integer drawCount;
    /** 是否使用 PLUS 币抵扣现金（普通套系可选） */
    private Boolean usePlusCoin;
    /** 优惠券ID */
    private Long couponId;
}
