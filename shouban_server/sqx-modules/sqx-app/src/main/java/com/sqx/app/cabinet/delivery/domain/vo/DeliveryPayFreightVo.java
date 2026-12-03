package com.sqx.app.cabinet.delivery.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DeliveryPayFreightVo {
    private String applyNo;
    private BigDecimal freightAmount;
    private String businessType;
    /** 消耗PLUS币数量 */
    private Integer plusCoinUsed;
    /** PLUS币抵扣金额 */
    private BigDecimal plusCoinDeduct;
    /** 优惠券抵扣金额 */
    private BigDecimal couponAmount;
    /** 现金应付运费 */
    private BigDecimal cashPayAmount;
    /** 最多可用PLUS币数量（预览） */
    private Integer maxPlusCoinUsable;
    /** 最多可抵扣金额（预览） */
    private BigDecimal maxPlusCoinDeduct;
    /** 是否需要现金支付 */
    private Boolean needPay;
}
