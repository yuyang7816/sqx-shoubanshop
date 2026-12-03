package com.sqx.app.mall.order.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MallOrderFreightPreviewVo {
    private BigDecimal goodsAmount;
    private BigDecimal freightAmount;
    private BigDecimal couponAmount;
    /** 最多可用 PLUS 币数量 */
    private Integer maxPlusCoinUsable;
    /** 最多可抵扣运费金额 */
    private BigDecimal maxPlusCoinDeduct;
    /** 使用 PLUS 币抵扣时消耗数量 */
    private Integer plusCoinUsed;
    /** 使用 PLUS 币抵扣时抵扣金额 */
    private BigDecimal plusCoinDeduct;
    /** 预估实付（商品+运费-优惠券-PLUS币抵扣） */
    private BigDecimal estimatedPayAmount;
    /** 用户 PLUS 币余额 */
    private BigDecimal plusCoinBalance;
}
