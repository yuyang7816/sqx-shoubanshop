package com.sqx.app.coin.support;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PlusCoinFreightDeductSupport {

    @Resource
    private PlusCoinConfigSupport plusCoinConfigSupport;
    @Resource
    private PlusCoinSpendSupport plusCoinSpendSupport;

    public PlusCoinFreightDeductResult preview(Long userId, BigDecimal freight) {
        return calculate(userId, freight, false);
    }

    public PlusCoinFreightDeductResult calculate(Long userId, BigDecimal freight, boolean usePlusCoin) {
        PlusCoinFreightDeductResult result = new PlusCoinFreightDeductResult();
        BigDecimal safeFreight = freight == null ? BigDecimal.ZERO : freight;
        result.setCashPayAmount(safeFreight);

        if (userId == null || safeFreight.compareTo(BigDecimal.ZERO) <= 0) {
            return result;
        }

        int coinsPerYuan = plusCoinConfigSupport.coinsPerYuan();
        BigDecimal balance = plusCoinSpendSupport.readBalance(userId);
        BigDecimal maxDeduct = safeFreight.multiply(plusCoinConfigSupport.freightMaxDeductRatio())
                .setScale(2, RoundingMode.DOWN);
        int maxCoinsByRatio = maxDeduct.multiply(BigDecimal.valueOf(coinsPerYuan))
                .setScale(0, RoundingMode.DOWN)
                .intValue();
        int maxCoins = Math.min(maxCoinsByRatio, balance.intValue());
        maxCoins = Math.max(0, maxCoins);

        result.setMaxPlusCoinUsable(maxCoins);
        result.setMaxPlusCoinDeduct(plusCoinConfigSupport.coinsToYuan(maxCoins));

        if (!usePlusCoin || maxCoins <= 0) {
            CashPayAmountSupport.enforceMinOnlinePay(safeFreight, result, plusCoinConfigSupport);
            return result;
        }

        result.setPlusCoinUsed(maxCoins);
        result.setPlusCoinDeduct(plusCoinConfigSupport.coinsToYuan(maxCoins));
        BigDecimal cashPay = safeFreight.subtract(result.getPlusCoinDeduct());
        if (cashPay.compareTo(BigDecimal.ZERO) < 0) {
            cashPay = BigDecimal.ZERO;
        }
        result.setCashPayAmount(cashPay.setScale(2, RoundingMode.HALF_UP));
        CashPayAmountSupport.enforceMinOnlinePay(safeFreight, result, plusCoinConfigSupport);
        return result;
    }
}
