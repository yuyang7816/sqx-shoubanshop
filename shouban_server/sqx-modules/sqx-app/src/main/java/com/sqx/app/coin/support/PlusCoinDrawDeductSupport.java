package com.sqx.app.coin.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.coin.db.service.IPlusCoinLedgerService;
import com.sqx.app.coin.db.service.IUserPlusCoinService;
import com.sqx.app.coin.domain.entity.PlusCoinLedger;
import com.sqx.app.coin.domain.entity.UserPlusCoin;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
public class PlusCoinDrawDeductSupport {

    @Resource
    private PlusCoinDrawConfigSupport plusCoinDrawConfigSupport;
    @Resource
    private IUserPlusCoinService iUserPlusCoinService;
    @Resource
    private IPlusCoinLedgerService iPlusCoinLedgerService;

    public PlusCoinDrawDeductResult calculate(Long userId,
                                              BigDecimal originalAmount,
                                              int drawCount,
                                              boolean usePlusCoin,
                                              boolean welfarePack,
                                              int plusCoinCostPerDraw) {
        PlusCoinDrawDeductResult result = new PlusCoinDrawDeductResult();
        result.setOriginalAmount(originalAmount);
        result.setPayAmount(originalAmount);

        int mandatoryCoins = 0;
        if (welfarePack && plusCoinCostPerDraw > 0) {
            mandatoryCoins = plusCoinCostPerDraw * drawCount;
        }
        result.setMandatoryCoins(mandatoryCoins);

        int optionalCoins = 0;
        BigDecimal optionalDeduct = BigDecimal.ZERO;
        if (!welfarePack && usePlusCoin && plusCoinDrawConfigSupport.isDrawDeductEnabled()) {
            optionalCoins = calcOptionalCoins(userId, originalAmount);
            optionalDeduct = plusCoinDrawConfigSupport.coinsToYuan(optionalCoins);
        }
        result.setOptionalCoins(optionalCoins);
        result.setOptionalDeductAmount(optionalDeduct);

        int totalCoins = mandatoryCoins + optionalCoins;
        result.setTotalCoins(totalCoins);

        BigDecimal payAmount = originalAmount.subtract(optionalDeduct);
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
            payAmount = BigDecimal.ZERO;
        }
        result.setPayAmount(payAmount.setScale(2, RoundingMode.HALF_UP));
        CashPayAmountSupport.enforceMinOnlinePayForDraw(result, plusCoinDrawConfigSupport);
        return result;
    }

    public BigDecimal readBalance(Long userId) {
        if (userId == null) {
            return BigDecimal.ZERO;
        }
        UserPlusCoin account = iUserPlusCoinService.getOne(new LambdaQueryWrapper<UserPlusCoin>()
                .eq(UserPlusCoin::getUserId, userId));
        if (account == null || account.getBalance() == null) {
            return BigDecimal.ZERO;
        }
        return account.getBalance();
    }

    private int calcOptionalCoins(Long userId, BigDecimal originalAmount) {
        if (userId == null || originalAmount == null || originalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        BigDecimal balance = readBalance(userId);
        if (balance.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }

        int maxByOrder = plusCoinDrawConfigSupport.maxCoinsPerOrder();
        BigDecimal maxByRatio = originalAmount
                .multiply(plusCoinDrawConfigSupport.maxDeductRatio())
                .multiply(BigDecimal.valueOf(plusCoinDrawConfigSupport.coinsPerYuan()))
                .setScale(0, RoundingMode.DOWN);
        int maxByRatioCoins = maxByRatio.intValue();

        int dailyRemain = dailyRemainCoins(userId);
        int maxCoins = Math.min(maxByOrder, maxByRatioCoins);
        maxCoins = Math.min(maxCoins, dailyRemain);
        maxCoins = Math.min(maxCoins, balance.intValue());
        return Math.max(0, maxCoins);
    }

    private int dailyRemainCoins(Long userId) {
        int dailyMax = plusCoinDrawConfigSupport.dailyMaxCoins();
        if (dailyMax <= 0) {
            return Integer.MAX_VALUE;
        }
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().atTime(LocalTime.MAX);
        BigDecimal used = iPlusCoinLedgerService.list(new LambdaQueryWrapper<PlusCoinLedger>()
                        .eq(PlusCoinLedger::getUserId, userId)
                        .eq(PlusCoinLedger::getDirection, 2)
                        .eq(PlusCoinLedger::getBizType, WelfareRewardGranter.BIZ_DRAW)
                        .between(PlusCoinLedger::getCreateTime, start, end))
                .stream()
                .map(PlusCoinLedger::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int remain = dailyMax - used.intValue();
        return Math.max(0, remain);
    }
}
