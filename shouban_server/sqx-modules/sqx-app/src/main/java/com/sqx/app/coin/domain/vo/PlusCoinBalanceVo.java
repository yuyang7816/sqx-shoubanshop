package com.sqx.app.coin.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PlusCoinBalanceVo {
    private BigDecimal balance;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
}
