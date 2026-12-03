package com.sqx.app.referral.withdraw.support;

import com.sqx.app.referral.constants.ReferralConstant;
import com.sqx.common.core.exception.BizException;
import com.sqx.system.db.service.ISysConfigService;
import lombok.Data;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * 提现配置读取与金额校验
 */
@Component
public class WithdrawConfigSupport {

    @Resource
    private ISysConfigService iSysConfigService;

    public WithdrawAmountResult validateAndCalculate(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("提现金额必须大于0");
        }

        BigDecimal maxAmount = readConfigAmount(ReferralConstant.withdraw.SYS_WITHDRAW_MAX);
        if (amount.compareTo(maxAmount) > 0) {
            throw new BizException("最大提现金额为" + maxAmount.stripTrailingZeros().toPlainString());
        }

        BigDecimal minAmount = readConfigAmount(ReferralConstant.withdraw.SYS_WITHDRAW_MIN);
        if (amount.compareTo(minAmount) < 0) {
            throw new BizException("最小提现金额为" + minAmount.stripTrailingZeros().toPlainString());
        }

        BigDecimal serviceFeeRate = readConfigAmount(ReferralConstant.withdraw.SYS_WITHDRAW_RATE);
        BigDecimal serviceFee = amount.multiply(serviceFeeRate);
        BigDecimal actualAmount = amount.subtract(serviceFee);

        WithdrawAmountResult result = new WithdrawAmountResult();
        result.setAmount(amount);
        result.setServiceFee(serviceFee);
        result.setActualAmount(actualAmount);
        result.setMinAmount(minAmount);
        result.setMaxAmount(maxAmount);
        result.setServiceFeeRate(serviceFeeRate);
        return result;
    }

    public WithdrawConfigVo readConfig() {
        WithdrawConfigVo vo = new WithdrawConfigVo();
        vo.setMinAmount(readConfigAmount(ReferralConstant.withdraw.SYS_WITHDRAW_MIN));
        vo.setMaxAmount(readConfigAmount(ReferralConstant.withdraw.SYS_WITHDRAW_MAX));
        vo.setServiceFeeRate(readConfigAmount(ReferralConstant.withdraw.SYS_WITHDRAW_RATE));
        return vo;
    }

    private BigDecimal readConfigAmount(String key) {
        return new BigDecimal(iSysConfigService.getConfigValue(key));
    }

    @Data
    public static class WithdrawAmountResult {
        private BigDecimal amount;
        private BigDecimal serviceFee;
        private BigDecimal actualAmount;
        private BigDecimal minAmount;
        private BigDecimal maxAmount;
        private BigDecimal serviceFeeRate;
    }

    @Data
    public static class WithdrawConfigVo {
        private BigDecimal minAmount;
        private BigDecimal maxAmount;
        private BigDecimal serviceFeeRate;
    }
}
