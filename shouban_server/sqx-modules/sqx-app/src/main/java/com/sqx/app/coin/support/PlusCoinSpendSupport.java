package com.sqx.app.coin.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.coin.db.service.IPlusCoinLedgerService;
import com.sqx.app.coin.db.service.IUserPlusCoinService;
import com.sqx.app.coin.domain.entity.PlusCoinLedger;
import com.sqx.app.coin.domain.entity.UserPlusCoin;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
public class PlusCoinSpendSupport {

    @Resource
    private IUserPlusCoinService iUserPlusCoinService;
    @Resource
    private IPlusCoinLedgerService iPlusCoinLedgerService;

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

    public void consume(Long userId, BigDecimal amount, Integer bizType, Long bizId, String remark) {
        if (userId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException(AppError.PLUS_COIN_AMOUNT_INVALID);
        }
        UserPlusCoin account = iUserPlusCoinService.getOne(new LambdaQueryWrapper<UserPlusCoin>()
                .eq(UserPlusCoin::getUserId, userId));
        if (account == null) {
            throw new BizException(AppError.PLUS_COIN_BALANCE_NOT_ENOUGH);
        }
        BigDecimal balance = account.getBalance() == null ? BigDecimal.ZERO : account.getBalance();
        if (balance.compareTo(amount) < 0) {
            throw new BizException(AppError.PLUS_COIN_BALANCE_NOT_ENOUGH);
        }
        BigDecimal totalExpense = account.getTotalExpense() == null ? BigDecimal.ZERO : account.getTotalExpense();
        account.setBalance(balance.subtract(amount));
        account.setTotalExpense(totalExpense.add(amount));
        iUserPlusCoinService.updateById(account);

        PlusCoinLedger ledger = new PlusCoinLedger();
        ledger.setUserId(userId);
        ledger.setDirection(2);
        ledger.setAmount(amount);
        ledger.setBizType(bizType);
        ledger.setBizId(bizId);
        ledger.setRemark(StringUtils.defaultIfBlank(remark, "PLUS币支出"));
        iPlusCoinLedgerService.save(ledger);
    }

    public int sumBizCountToday(Long userId, Integer bizType) {
        if (userId == null || bizType == null) {
            return 0;
        }
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().atTime(LocalTime.MAX);
        return iPlusCoinLedgerService.list(new LambdaQueryWrapper<PlusCoinLedger>()
                        .eq(PlusCoinLedger::getUserId, userId)
                        .eq(PlusCoinLedger::getDirection, 2)
                        .eq(PlusCoinLedger::getBizType, bizType)
                        .between(PlusCoinLedger::getCreateTime, start, end))
                .stream()
                .map(PlusCoinLedger::getBizId)
                .filter(id -> id != null && id > 0)
                .mapToInt(Long::intValue)
                .sum();
    }

    public int countBizToday(Long userId, Integer bizType, Long bizId) {
        if (userId == null || bizType == null) {
            return 0;
        }
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().atTime(LocalTime.MAX);
        LambdaQueryWrapper<PlusCoinLedger> wrapper = new LambdaQueryWrapper<PlusCoinLedger>()
                .eq(PlusCoinLedger::getUserId, userId)
                .eq(PlusCoinLedger::getDirection, 2)
                .eq(PlusCoinLedger::getBizType, bizType)
                .between(PlusCoinLedger::getCreateTime, start, end);
        if (bizId != null) {
            wrapper.eq(PlusCoinLedger::getBizId, bizId);
        }
        return (int) iPlusCoinLedgerService.count(wrapper);
    }
}
