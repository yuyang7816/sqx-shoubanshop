package com.sqx.app.coin.support;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PlusCoinDrawDeductResult {
    private int optionalCoins;
    private BigDecimal optionalDeductAmount = BigDecimal.ZERO;
    private int mandatoryCoins;
    private int totalCoins;
    private BigDecimal payAmount;
    private BigDecimal originalAmount;
}
