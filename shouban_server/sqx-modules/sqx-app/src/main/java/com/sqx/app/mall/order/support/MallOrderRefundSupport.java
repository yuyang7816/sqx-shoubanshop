package com.sqx.app.mall.order.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.sqx.app.coupon.service.CouponService;
import com.sqx.app.mall.goods.db.service.IMallGoodsService;
import com.sqx.app.mall.goods.domain.entity.MallGoods;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.mall.order.enums.MallOrderStatus;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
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
 * 商城订单退款：原路/余额退回、库存与优惠券回滚。
 */
@Slf4j
@Component
public class MallOrderRefundSupport {

    private static final String PAY_TYPE_BALANCE = "balance";
    private static final int TX_TYPE_REFUND = 3;
    private static final int TX_DIRECTION_IN = 1;
    private static final int TX_BIZ_REFUND = 5;
    private static final int TX_STATUS_DONE = 2;

    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private IMallGoodsService iMallGoodsService;
    @Resource
    private CouponService couponService;
    @Resource
    private IPayService iPayService;
    @Resource
    private MallOrderPlusCoinFreightSupport mallOrderPlusCoinFreightSupport;

    /**
     * 判断订单是否已支付（兼容 payTime 缺失或状态未同步的边界情况）。
     */
    public boolean isPaidOrder(MallOrder order) {
        if (order == null) {
            return false;
        }
        if (order.getPayTime() != null) {
            return true;
        }
        if (StringUtils.isNotBlank(order.getTransactionId())) {
            return true;
        }
        if (StringUtils.isNotBlank(order.getPayType())) {
            return true;
        }
        Integer status = order.getStatus();
        return Objects.equals(status, MallOrderStatus.WAIT_SHIP.getCode())
                || Objects.equals(status, MallOrderStatus.SHIPPED.getCode())
                || Objects.equals(status, MallOrderStatus.COMPLETED.getCode())
                || Objects.equals(status, MallOrderStatus.AFTER_SALE.getCode());
    }

    /**
     * 已支付订单退款（幂等）。
     */
    public void refundPaidOrder(MallOrder order, String reason) {
        if (!isPaidOrder(order)) {
            log.warn("商城订单未支付，跳过退款: orderId={}, status={}",
                    order == null ? null : order.getId(),
                    order == null ? null : order.getStatus());
            return;
        }
        if (isAlreadyRefunded(order.getId())) {
            log.info("商城订单已退款，跳过: orderId={}", order.getId());
            return;
        }
        BigDecimal refundAmount = order.getPayAmount();
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            restoreResources(order);
            return;
        }

        restoreResources(order);
        refundMoney(order, refundAmount, reason);
    }

    private boolean isAlreadyRefunded(Long orderId) {
        return iUserWalletTransactionService.count(new LambdaQueryWrapper<UserWalletTransaction>()
                .eq(UserWalletTransaction::getBizId, orderId)
                .eq(UserWalletTransaction::getTransactionType, TX_TYPE_REFUND)
                .eq(UserWalletTransaction::getStatus, TX_STATUS_DONE)) > 0;
    }

    private void restoreResources(MallOrder order) {
        restoreStock(order);
        couponService.restore(order.getCouponId(), order.getId());
        mallOrderPlusCoinFreightSupport.refundIfNeeded(order, "商城订单退款退回PLUS币");
    }

    private void restoreStock(MallOrder order) {
        if (order.getGoodsId() == null || order.getQuantity() == null || order.getQuantity() <= 0) {
            return;
        }
        if (!Objects.equals(order.getStatus(), MallOrderStatus.WAIT_SHIP.getCode())
                && !Objects.equals(order.getStatus(), MallOrderStatus.AFTER_SALE.getCode())) {
            return;
        }
        iMallGoodsService.update(new LambdaUpdateWrapper<MallGoods>()
                .eq(MallGoods::getId, order.getGoodsId())
                .setSql("stock = stock + " + order.getQuantity()
                        + ", sales = CASE WHEN sales >= " + order.getQuantity()
                        + " THEN sales - " + order.getQuantity() + " ELSE 0 END"));
    }

    private void refundMoney(MallOrder order, BigDecimal refundAmount, String reason) {
        String payType = StringUtils.trimToEmpty(order.getPayType());
        if (Objects.equals(payType, PAY_TYPE_BALANCE)) {
            refundToWallet(order, refundAmount, reason);
            return;
        }
        String channel = resolveRefundChannel(payType);
        if (channel != null) {
            refundViaChannel(order, refundAmount, reason, channel);
            return;
        }
        throw new BizException("无法识别支付方式，请联系客服处理退款");
    }

    private String resolveRefundChannel(String payType) {
        if (Objects.equals(payType, PayChannel.WX.getValue())
                || Objects.equals(payType, "wechat")) {
            return PayChannel.WX.getValue();
        }
        if (Objects.equals(payType, PayChannel.ALI.getValue())
                || Objects.equals(payType, "alipay")) {
            return PayChannel.ALI.getValue();
        }
        return null;
    }

    private void refundToWallet(MallOrder order, BigDecimal refundAmount, String reason) {
        ensureWalletExists(order.getUserId());
        if (iUserWalletService.incr(order.getUserId(), refundAmount) <= 0) {
            throw new BizException("退款失败，请稍后重试");
        }
        saveRefundTransaction(order, refundAmount, reason, PAY_TYPE_BALANCE);
        log.info("商城订单余额退款成功: orderId={}, userId={}, amount={}",
                order.getId(), order.getUserId(), refundAmount);
    }

    private void refundViaChannel(MallOrder order, BigDecimal refundAmount, String reason, String channel) {
        RefundRequest request = new RefundRequest();
        request.setChannel(channel);
        request.setOrderNo(order.getOrderNo());
        request.setAmount(refundAmount);
        request.setRefundAmount(refundAmount);
        request.setReason(StringUtils.defaultIfBlank(reason, "商城订单退款"));
        if (Objects.equals(channel, PayChannel.WX.getValue())) {
            request.setAppId(resolveWxAppId());
        }
        try {
            iPayService.refund(request);
            saveRefundTransaction(order, refundAmount, reason, channel);
            log.info("商城订单渠道退款成功: orderId={}, channel={}, amount={}",
                    order.getId(), channel, refundAmount);
        } catch (Exception e) {
            log.error("商城订单渠道退款失败: orderId={}, channel={}", order.getId(), channel, e);
            throw new BizException("退款失败：" + StringUtils.defaultIfBlank(e.getMessage(), "支付渠道异常"));
        }
    }

    private void saveRefundTransaction(MallOrder order, BigDecimal refundAmount, String reason, String channel) {
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setUserId(order.getUserId());
        transaction.setAmount(refundAmount);
        transaction.setTransactionType(TX_TYPE_REFUND);
        transaction.setDirection(TX_DIRECTION_IN);
        transaction.setBizType(TX_BIZ_REFUND);
        transaction.setBizId(order.getId());
        transaction.setStatus(TX_STATUS_DONE);
        transaction.setTitle("商城订单退款");
        transaction.setDescription(StringUtils.defaultIfBlank(reason, "商城订单退款"));
        transaction.setExtraData(String.format("{\"orderNo\":\"%s\",\"payType\":\"%s\",\"refundNo\":\"RF%s\"}",
                order.getOrderNo(), channel, GenUtil.genOrderNo()));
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
