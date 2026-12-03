package com.sqx.app.cabinet.delivery.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.cabinet.delivery.domain.entity.DeliveryApply;
import com.sqx.app.coin.db.service.IPlusCoinLedgerService;
import com.sqx.app.coin.domain.entity.PlusCoinLedger;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.pay.domain.RefundRequest;
import com.sqx.common.pay.enums.PayChannel;
import com.sqx.common.pay.enums.PayConfigCache;
import com.sqx.common.pay.service.IPayService;
import com.sqx.common.redis.utils.ConfigUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * 赏袋发货运费退款：取消发货时退回 PLUS 币、余额及微信/支付宝。
 */
@Slf4j
@Component
public class DeliveryFreightRefundSupport {

    private static final String PAY_TYPE_BALANCE = "balance";
    private static final int TX_TYPE_REFUND = 3;
    private static final int TX_DIRECTION_IN = 1;
    private static final int TX_BIZ_REFUND = 5;
    private static final int TX_STATUS_DONE = 2;
    private static final int TX_TYPE_PAY = 2;
    private static final int TX_DIRECTION_OUT = 2;

    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private IPlusCoinLedgerService iPlusCoinLedgerService;
    @Resource
    private WelfareRewardGranter welfareRewardGranter;
    @Resource
    private IPayService iPayService;

    public void refundFreight(DeliveryApply apply, String reason) {
        if (apply == null || apply.getId() == null || apply.getUserId() == null) {
            return;
        }
        refundPlusCoinIfNeeded(apply, reason);
        refundCashIfNeeded(apply, reason);
    }

    private void refundPlusCoinIfNeeded(DeliveryApply apply, String reason) {
        BigDecimal plusCoinUsed = apply.getPlusCoinUsed();
        if (plusCoinUsed == null || plusCoinUsed.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        if (isPlusCoinRefunded(apply.getId())) {
            return;
        }
        long spent = iPlusCoinLedgerService.count(new LambdaQueryWrapper<PlusCoinLedger>()
                .eq(PlusCoinLedger::getUserId, apply.getUserId())
                .eq(PlusCoinLedger::getDirection, 2)
                .eq(PlusCoinLedger::getBizType, WelfareRewardGranter.BIZ_DELIVERY_FREIGHT)
                .eq(PlusCoinLedger::getBizId, apply.getId()));
        if (spent <= 0) {
            return;
        }
        welfareRewardGranter.grantPlusCoin(
                apply.getUserId(),
                plusCoinUsed,
                WelfareRewardGranter.BIZ_DELIVERY_FREIGHT,
                apply.getId(),
                StringUtils.defaultIfBlank(reason, "发货运费退回") + "：" + apply.getApplyNo());
        log.info("发货运费PLUS币退回: applyId={}, userId={}, amount={}",
                apply.getId(), apply.getUserId(), plusCoinUsed);
    }

    private void refundCashIfNeeded(DeliveryApply apply, String reason) {
        if (!Objects.equals(apply.getFreightPaid(), 1)) {
            return;
        }
        BigDecimal cashAmount = apply.getCashPayAmount();
        if (cashAmount == null || cashAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        if (isCashRefunded(apply.getId())) {
            return;
        }
        UserWalletTransaction balancePay = findBalancePayment(apply);
        if (balancePay != null) {
            refundToWallet(apply, cashAmount, reason, PAY_TYPE_BALANCE);
            return;
        }
        String channel = resolveRefundChannel(findChannelPaymentType(apply));
        if (channel != null) {
            refundViaChannel(apply, cashAmount, reason, channel);
            return;
        }
        throw new BizException("运费退款失败，请联系客服处理");
    }

    private boolean isPlusCoinRefunded(Long applyId) {
        return iPlusCoinLedgerService.count(new LambdaQueryWrapper<PlusCoinLedger>()
                .eq(PlusCoinLedger::getBizType, WelfareRewardGranter.BIZ_DELIVERY_FREIGHT)
                .eq(PlusCoinLedger::getBizId, applyId)
                .eq(PlusCoinLedger::getDirection, 1)
                .like(PlusCoinLedger::getRemark, "退回")) > 0;
    }

    private boolean isCashRefunded(Long applyId) {
        return iUserWalletTransactionService.count(new LambdaQueryWrapper<UserWalletTransaction>()
                .eq(UserWalletTransaction::getBizId, applyId)
                .eq(UserWalletTransaction::getTransactionType, TX_TYPE_REFUND)
                .eq(UserWalletTransaction::getStatus, TX_STATUS_DONE)) > 0;
    }

    private UserWalletTransaction findBalancePayment(DeliveryApply apply) {
        return iUserWalletTransactionService.getOne(new LambdaQueryWrapper<UserWalletTransaction>()
                .eq(UserWalletTransaction::getUserId, apply.getUserId())
                .eq(UserWalletTransaction::getBizId, apply.getId())
                .eq(UserWalletTransaction::getTransactionType, TX_TYPE_PAY)
                .eq(UserWalletTransaction::getDirection, TX_DIRECTION_OUT)
                .eq(UserWalletTransaction::getStatus, TX_STATUS_DONE)
                .orderByDesc(UserWalletTransaction::getId)
                .last("limit 1"));
    }

    private String findChannelPaymentType(DeliveryApply apply) {
        UserWalletTransaction tx = iUserWalletTransactionService.getOne(new LambdaQueryWrapper<UserWalletTransaction>()
                .eq(UserWalletTransaction::getUserId, apply.getUserId())
                .eq(UserWalletTransaction::getBizId, apply.getId())
                .eq(UserWalletTransaction::getTransactionType, TX_TYPE_PAY)
                .eq(UserWalletTransaction::getStatus, TX_STATUS_DONE)
                .orderByDesc(UserWalletTransaction::getId)
                .last("limit 1"));
        if (tx == null || StringUtils.isBlank(tx.getExtraData())) {
            return null;
        }
        String extra = tx.getExtraData();
        if (extra.contains("\"bizType\":\"delivery_freight\"")) {
            if (extra.contains("\"payType\":\"wx\"") || extra.contains("wechat")) {
                return PayChannel.WX.getValue();
            }
            if (extra.contains("\"payType\":\"ali\"") || extra.contains("alipay")) {
                return PayChannel.ALI.getValue();
            }
        }
        return null;
    }

    private String resolveRefundChannel(String payType) {
        if (StringUtils.isBlank(payType)) {
            return PayChannel.WX.getValue();
        }
        if (Objects.equals(payType, PayChannel.WX.getValue()) || Objects.equals(payType, "wechat")) {
            return PayChannel.WX.getValue();
        }
        if (Objects.equals(payType, PayChannel.ALI.getValue()) || Objects.equals(payType, "alipay")) {
            return PayChannel.ALI.getValue();
        }
        return payType;
    }

    private void refundToWallet(DeliveryApply apply, BigDecimal refundAmount, String reason, String channel) {
        ensureWalletExists(apply.getUserId());
        if (iUserWalletService.incr(apply.getUserId(), refundAmount) <= 0) {
            throw new BizException("运费退款失败，请稍后重试");
        }
        saveRefundTransaction(apply, refundAmount, reason, channel);
        log.info("发货运费余额退回: applyId={}, userId={}, amount={}",
                apply.getId(), apply.getUserId(), refundAmount);
    }

    private void refundViaChannel(DeliveryApply apply, BigDecimal refundAmount, String reason, String channel) {
        RefundRequest request = new RefundRequest();
        request.setChannel(channel);
        request.setOrderNo(apply.getApplyNo());
        request.setAmount(refundAmount);
        request.setRefundAmount(refundAmount);
        request.setReason(StringUtils.defaultIfBlank(reason, "发货运费退款"));
        if (Objects.equals(channel, PayChannel.WX.getValue())) {
            request.setAppId(resolveWxAppId());
        }
        try {
            iPayService.refund(request);
            saveRefundTransaction(apply, refundAmount, reason, channel);
            log.info("发货运费渠道退回: applyId={}, channel={}, amount={}",
                    apply.getId(), channel, refundAmount);
        } catch (Exception e) {
            log.error("发货运费渠道退款失败: applyId={}, channel={}", apply.getId(), channel, e);
            throw new BizException("运费退款失败：" + StringUtils.defaultIfBlank(e.getMessage(), "支付渠道异常"));
        }
    }

    private void saveRefundTransaction(DeliveryApply apply, BigDecimal refundAmount, String reason, String channel) {
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setUserId(apply.getUserId());
        transaction.setAmount(refundAmount);
        transaction.setTransactionType(TX_TYPE_REFUND);
        transaction.setDirection(TX_DIRECTION_IN);
        transaction.setBizType(TX_BIZ_REFUND);
        transaction.setBizId(apply.getId());
        transaction.setStatus(TX_STATUS_DONE);
        transaction.setTitle("发货运费退款");
        transaction.setDescription(StringUtils.defaultIfBlank(reason, "发货运费退款"));
        transaction.setExtraData(String.format("{\"orderNo\":\"%s\",\"payType\":\"%s\",\"refundNo\":\"RF%s\",\"bizType\":\"delivery_freight\"}",
                apply.getApplyNo(), channel, GenUtil.genOrderNo()));
        iUserWalletTransactionService.save(transaction);
    }

    private void ensureWalletExists(Long userId) {
        UserWallet wallet = iUserWalletService.getOne(new LambdaQueryWrapper<UserWallet>()
                .eq(UserWallet::getUserId, userId)
                .last("limit 1"));
        if (wallet != null) {
            return;
        }
        UserWallet newWallet = new UserWallet();
        newWallet.setUserId(userId);
        newWallet.setAmount(BigDecimal.ZERO);
        iUserWalletService.save(newWallet);
    }

    private String resolveWxAppId() {
        String appId = ConfigUtil.getConfigValueOrDefault(PayConfigCache.WX_H5_APP_ID.getCode());
        if (StringUtils.isNotBlank(appId)) {
            return appId;
        }
        appId = ConfigUtil.getConfigValueOrDefault(PayConfigCache.WX_JSAPI_APP_ID.getCode());
        if (StringUtils.isNotBlank(appId)) {
            return appId;
        }
        return ConfigUtil.getConfigValueOrDefault(PayConfigCache.WX_APP_ID.getCode());
    }
}
