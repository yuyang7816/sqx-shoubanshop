package com.sqx.app.mall.order.domain.bo;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class MallOrderFreightPreviewBo {
    @NotNull(message = "商品ID不能为空")
    private Long goodsId;
    @Min(value = 1, message = "数量至少为1")
    private Integer quantity = 1;
    /** 1快递 2入赏袋 */
    @NotNull(message = "配送方式不能为空")
    private Integer deliveryType;
    private Long couponId;
    /** 预览时是否使用 PLUS 币抵扣 */
    private Boolean usePlusCoin;
}
