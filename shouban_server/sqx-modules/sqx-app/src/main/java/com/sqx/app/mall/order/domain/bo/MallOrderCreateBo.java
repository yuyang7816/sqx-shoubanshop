package com.sqx.app.mall.order.domain.bo;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class MallOrderCreateBo {
    @NotNull(message = "商品ID不能为空")
    private Long goodsId;
    @Min(value = 1, message = "数量至少为1")
    private Integer quantity = 1;
    private Long addressId;
    private Long couponId;
    /** 1快递 2入赏袋 */
    @NotNull(message = "配送方式不能为空")
    private Integer deliveryType;
    private String remark;
    /** 是否使用 PLUS 币抵扣订单金额 */
    private Boolean usePlusCoin;
}
