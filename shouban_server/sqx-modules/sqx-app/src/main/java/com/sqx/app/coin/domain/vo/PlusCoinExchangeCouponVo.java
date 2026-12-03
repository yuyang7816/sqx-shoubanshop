package com.sqx.app.coin.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PlusCoinExchangeCouponVo {
    private Long templateId;
    private String name;
    private BigDecimal amount;
    private BigDecimal threshold;
    private Integer coinCost;
    private Integer dailyExchangeLimit;
    private Integer todayRemain;
    private Boolean canExchange;
}
