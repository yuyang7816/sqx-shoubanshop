package com.sqx.app.prize.draw.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DrawOrderPreviewVo {
    private BigDecimal originalAmount;
    private BigDecimal payAmount;
    private BigDecimal plusCoinUsed;
    private BigDecimal plusCoinDeduct;
    private BigDecimal couponAmount;
    private Integer maxPlusCoinUsable;
    private BigDecimal maxPlusCoinDeduct;
    private Integer mandatoryCoins;
    private Boolean welfarePack;
    private Boolean drawDeductEnabled;
    private BigDecimal plusCoinBalance;
    private Boolean needPay;
}
