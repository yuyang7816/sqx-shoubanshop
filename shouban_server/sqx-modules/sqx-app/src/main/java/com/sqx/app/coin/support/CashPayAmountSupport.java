package com.sqx.app.coin.support;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 线上支付最低金额（微信/支付宝等渠道不支持 0 元）。
 */
public final class CashPayAmountSupport {

    public static final BigDecimal MIN_ONLINE_PAY_AMOUNT = new BigDecimal("0.10");

    private CashPayAmountSupport() {
    }

    /**
     * 抵扣后现金应付 &lt;= 0 且原应付 &gt; 0 时，保留最低线上支付金额并相应减少 PLUS 抵扣。
     */
    public static void enforceMinOnlinePay(BigDecimal payableBeforePlus,
                                           PlusCoinFreightDeductResult result,
                                           PlusCoinConfigSupport config) {
        if (result == null) {
            return;
        }
        BigDecimal payable = payableBeforePlus == null ? BigDecimal.ZERO : payableBeforePlus;
        if (payable.compareTo(BigDecimal.ZERO) <= 0) {
            result.setCashPayAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            return;
        }
        BigDecimal cash = result.getCashPayAmount() == null ? payable : result.getCashPayAmount();
        if (cash.compareTo(MIN_ONLINE_PAY_AMOUNT) > 0) {
            result.setCashPayAmount(cash.setScale(2, RoundingMode.HALF_UP));
            return;
        }

        BigDecimal minCash = resolveMinCash(payable);
        if (result.getPlusCoinUsed() <= 0) {
            result.setCashPayAmount(minCash);
            return;
        }

        BigDecimal maxDeduct = payable.subtract(minCash);
        if (maxDeduct.compareTo(BigDecimal.ZERO) < 0) {
            result.setPlusCoinUsed(0);
            result.setPlusCoinDeduct(BigDecimal.ZERO);
            result.setCashPayAmount(minCash);
            return;
        }

        int maxCoins = maxDeduct.multiply(BigDecimal.valueOf(config.coinsPerYuan()))
                .setScale(0, RoundingMode.DOWN)
                .intValue();
        maxCoins = Math.min(maxCoins, result.getPlusCoinUsed());
        result.setPlusCoinUsed(maxCoins);
        result.setPlusCoinDeduct(config.coinsToYuan(maxCoins));

        BigDecimal newCash = payable.subtract(result.getPlusCoinDeduct());
        if (newCash.compareTo(minCash) < 0) {
            newCash = minCash;
        }
        result.setCashPayAmount(newCash.setScale(2, RoundingMode.HALF_UP));
    }

    /**
     * 抽奖订单：福利套系纯 PLUS 币支付不走线上渠道；其余场景保留最低线上支付金额。
     */
    public static void enforceMinOnlinePayForDraw(PlusCoinDrawDeductResult result,
                                                  PlusCoinDrawConfigSupport config) {
        if (result == null || result.getOriginalAmount() == null
                || result.getOriginalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        BigDecimal payAmount = result.getPayAmount() == null ? result.getOriginalAmount() : result.getPayAmount();
        if (payAmount.compareTo(MIN_ONLINE_PAY_AMOUNT) > 0) {
            result.setPayAmount(payAmount.setScale(2, RoundingMode.HALF_UP));
            return;
        }
        if (result.getMandatoryCoins() > 0 && result.getOptionalCoins() <= 0) {
            result.setPayAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            return;
        }

        BigDecimal minCash = resolveMinCash(result.getOriginalAmount());
        if (result.getOptionalCoins() <= 0) {
            result.setPayAmount(minCash);
            return;
        }

        BigDecimal maxOptionalDeduct = result.getOriginalAmount().subtract(minCash);
        if (maxOptionalDeduct.compareTo(BigDecimal.ZERO) < 0) {
            result.setOptionalCoins(0);
            result.setOptionalDeductAmount(BigDecimal.ZERO);
            result.setTotalCoins(result.getMandatoryCoins());
            result.setPayAmount(minCash);
            return;
        }

        int maxOptionalCoins = maxOptionalDeduct.multiply(BigDecimal.valueOf(config.coinsPerYuan()))
                .setScale(0, RoundingMode.DOWN)
                .intValue();
        maxOptionalCoins = Math.min(maxOptionalCoins, result.getOptionalCoins());
        result.setOptionalCoins(maxOptionalCoins);
        result.setOptionalDeductAmount(config.coinsToYuan(maxOptionalCoins));
        result.setTotalCoins(result.getMandatoryCoins() + maxOptionalCoins);

        BigDecimal newPay = result.getOriginalAmount().subtract(result.getOptionalDeductAmount());
        if (newPay.compareTo(minCash) < 0) {
            newPay = minCash;
        }
        result.setPayAmount(newPay.setScale(2, RoundingMode.HALF_UP));
    }

    private static BigDecimal resolveMinCash(BigDecimal payable) {
        if (payable.compareTo(MIN_ONLINE_PAY_AMOUNT) < 0) {
            return payable.setScale(2, RoundingMode.HALF_UP);
        }
        return MIN_ONLINE_PAY_AMOUNT;
    }
}
