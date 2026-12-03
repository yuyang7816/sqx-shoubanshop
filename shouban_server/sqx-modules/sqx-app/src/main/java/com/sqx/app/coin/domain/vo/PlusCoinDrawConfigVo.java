package com.sqx.app.coin.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PlusCoinDrawConfigVo {
    private Boolean enabled;
    private Integer coinsPerYuan;
    private Integer maxCoinsPerOrder;
    private BigDecimal maxDeductRatio;
    private Integer dailyMaxCoins;
    private BigDecimal balance;
}
