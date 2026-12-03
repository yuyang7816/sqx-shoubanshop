package com.sqx.app.mall.order.support;

import com.sqx.app.coin.support.CashPayAmountSupport;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 商城订单金额计算器（纯 Java，便于单元测试）。
 */
public final class MallOrderAmountCalculator {

    public static final BigDecimal DEFAULT_FREIGHT_BASE = new BigDecimal("5");
    public static final BigDecimal DEFAULT_FREE_SHIPPING_THRESHOLD = new BigDecimal("100");

    private MallOrderAmountCalculator() {
    }

    /**
     * 计算运费：商品金额满门槛包邮，否则收取基础运费。包邮门槛 &lt;= 0 表示不设包邮。
     */
    public static BigDecimal calcFreight(BigDecimal goodsAmount) {
        return calcFreight(goodsAmount, DEFAULT_FREIGHT_BASE, DEFAULT_FREE_SHIPPING_THRESHOLD);
    }

    public static BigDecimal calcFreight(BigDecimal goodsAmount, BigDecimal freightBase, BigDecimal freeThreshold) {
        if (goodsAmount == null || freightBase == null || freeThreshold == null) {
            throw new IllegalArgumentException("amount arguments must not be null");
        }
        if (freeThreshold.compareTo(BigDecimal.ZERO) > 0
                && goodsAmount.compareTo(freeThreshold) >= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return freightBase.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 计算实付金额：商品金额 + 运费 - 优惠券抵扣（不小于 0）。
     */
    public static BigDecimal calcPayAmount(BigDecimal goodsAmount, BigDecimal freightAmount, BigDecimal couponAmount) {
        return calcPayAmount(goodsAmount, freightAmount, couponAmount, BigDecimal.ZERO);
    }

    /**
     * 计算实付金额：商品金额 + 运费 - 优惠券 - PLUS 币抵扣（不小于 0）。
     */
    public static BigDecimal calcPayAmount(BigDecimal goodsAmount,
                                          BigDecimal freightAmount,
                                          BigDecimal couponAmount,
                                          BigDecimal plusCoinDeduct) {
        if (goodsAmount == null) {
            throw new IllegalArgumentException("goodsAmount must not be null");
        }
        BigDecimal freight = freightAmount == null ? BigDecimal.ZERO : freightAmount;
        BigDecimal coupon = couponAmount == null ? BigDecimal.ZERO : couponAmount;
        BigDecimal plusDeduct = plusCoinDeduct == null ? BigDecimal.ZERO : plusCoinDeduct;
        BigDecimal total = goodsAmount.add(freight).subtract(coupon).subtract(plusDeduct);
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            total = BigDecimal.ZERO;
        }
        total = total.setScale(2, RoundingMode.HALF_UP);
        BigDecimal originalTotal = goodsAmount.add(freight).setScale(2, RoundingMode.HALF_UP);
        if (originalTotal.compareTo(BigDecimal.ZERO) > 0
                && total.compareTo(CashPayAmountSupport.MIN_ONLINE_PAY_AMOUNT) <= 0) {
            if (originalTotal.compareTo(CashPayAmountSupport.MIN_ONLINE_PAY_AMOUNT) < 0) {
                return originalTotal;
            }
            return CashPayAmountSupport.MIN_ONLINE_PAY_AMOUNT;
        }
        return total;
    }
}
