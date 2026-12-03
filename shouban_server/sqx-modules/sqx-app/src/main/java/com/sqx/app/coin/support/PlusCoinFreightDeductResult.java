package com.sqx.app.coin.support;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PlusCoinFreightDeductResult {
    private int plusCoinUsed;
    private BigDecimal plusCoinDeduct = BigDecimal.ZERO;
    private BigDecimal cashPayAmount = BigDecimal.ZERO;
    private int maxPlusCoinUsable;
    private BigDecimal maxPlusCoinDeduct = BigDecimal.ZERO;
}
