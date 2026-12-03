package com.sqx.app.base.pay.business.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.shiro.utils.UserContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Objects;

@Slf4j
@Service
public class WalletRechargePayHandler implements PayBusinessHandler {

    private static final int STATUS_PENDING = 1;
    private static final int STATUS_COMPLETED = 2;
    private static final int STATUS_FAILED = 4;
    private static final String ORDER_PREFIX = "WR";

    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private IUserWalletService iUserWalletService;

    @Override
    public BusinessType businessType() {
        return BusinessType.WALLET_RECHARGE;
    }

    @Override
    public boolean supports(String orderNo) {
        return StringUtils.isNotBlank(orderNo) && orderNo.startsWith(ORDER_PREFIX);
    }

    @Override
    public void validateBeforePay(BusinessParam param) {
        UserWalletTransaction transaction = getPendingTransaction(param.getOrderNo());
        if (transaction == null) {
            throw new BizException("充值订单不存在或已处理");
        }
        Long currentUserId = UserContextHolder.getAppUserId();
        if (currentUserId != null && !Objects.equals(transaction.getUserId(), currentUserId)) {
            throw new BizException("无权支付该充值订单");
        }
        if (param.getAmount() != null && transaction.getAmount().compareTo(param.getAmount()) != 0) {
            throw new BizException("充值金额不一致");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onPaymentSuccess(String channel, String orderNo, String tradeNo) {
        UserWalletTransaction transaction = getPendingTransaction(orderNo);
        if (transaction == null) {
            log.info("充值订单已处理，幂等跳过: {}", orderNo);
            return;
        }

        iUserWalletService.incr(transaction.getUserId(), transaction.getAmount());

        transaction.setStatus(STATUS_COMPLETED);
        transaction.setDescription("余额充值成功");
        transaction.setExtraData(buildExtraData(orderNo, channel, tradeNo));
        iUserWalletTransactionService.updateById(transaction);
    }

    @Override
    public void onPaymentFailed(String channel, String orderNo, String tradeNo) {
        UserWalletTransaction transaction = getPendingTransaction(orderNo);
        if (transaction == null) {
            return;
        }
        transaction.setStatus(STATUS_FAILED);
        transaction.setDescription("余额充值失败");
        transaction.setExtraData(buildExtraData(orderNo, channel, tradeNo));
        iUserWalletTransactionService.updateById(transaction);
    }

    private UserWalletTransaction getPendingTransaction(String orderNo) {
        return iUserWalletTransactionService.getOne(new LambdaQueryWrapper<UserWalletTransaction>()
                .eq(UserWalletTransaction::getExtraData, orderNo)
                .eq(UserWalletTransaction::getTransactionType, 1)
                .eq(UserWalletTransaction::getStatus, STATUS_PENDING)
                .last("limit 1"));
    }

    private String buildExtraData(String orderNo, String channel, String tradeNo) {
        return String.format("{\"orderNo\":\"%s\",\"channel\":\"%s\",\"tradeNo\":\"%s\"}",
                orderNo,
                Objects.toString(channel, ""),
                Objects.toString(tradeNo, ""));
    }
}
