package com.sqx.app.cabinet.delivery.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class DeliveryPayFreightBo {
    @NotNull(message = "申请ID不能为空")
    private Long id;
    /** 是否使用PLUS币抵扣运费 */
    private Boolean usePlusCoin;
    /** 优惠券ID */
    private Long couponId;
}
