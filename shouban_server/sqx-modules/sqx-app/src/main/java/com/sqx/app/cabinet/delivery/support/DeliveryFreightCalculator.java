package com.sqx.app.cabinet.delivery.support;

import java.math.BigDecimal;

/**
 * 赏袋发货运费计算器（满 N 件包邮）。
 */
public final class DeliveryFreightCalculator {

    public static final BigDecimal DEFAULT_FREIGHT_BASE = new BigDecimal("10");
    public static final int DEFAULT_FREE_COUNT = 6;

    private DeliveryFreightCalculator() {
    }

    public static BigDecimal calcFreight(int itemCount, BigDecimal baseFreight, int freeCount) {
        if (itemCount <= 0) {
            return BigDecimal.ZERO;
        }
        if (itemCount >= freeCount) {
            return BigDecimal.ZERO;
        }
        return baseFreight == null ? DEFAULT_FREIGHT_BASE : baseFreight;
    }
}
