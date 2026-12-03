package com.sqx.app.coin.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PlusCoinExchangeConfigVo {
    private BigDecimal balance;
    private Integer coinsPerYuan;
    private BigDecimal freightMaxDeductRatio;
    private Integer turntableCost;
    private Integer turntableDailyMax;
    private Integer turntableTodayUsed;
    private Long turntableChance;
    private List<PlusCoinExchangeCouponVo> coupons;
}
