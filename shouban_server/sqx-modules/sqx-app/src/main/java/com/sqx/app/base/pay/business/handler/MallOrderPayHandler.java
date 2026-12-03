package com.sqx.app.base.pay.business.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.messages.support.AppInboxNotifier;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.cabinet.bag.db.service.ICabinetItemService;
import com.sqx.app.cabinet.bag.domain.entity.CabinetItem;
import com.sqx.app.coupon.domain.entity.UserCoupon;
import com.sqx.app.coupon.service.CouponService;
import com.sqx.app.mall.goods.db.service.IMallGoodsService;
import com.sqx.app.mall.goods.domain.entity.MallGoods;
import com.sqx.app.mall.order.db.service.IMallOrderLogService;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.mall.order.domain.entity.MallOrderLog;
import com.sqx.app.mall.order.enums.MallOrderStatus;
import com.sqx.app.mall.order.support.MallOrderAmountCalculator;
import com.sqx.app.mall.order.support.MallOrderRefundSupport;
import com.sqx.app.referral.support.InviteRewardTrigger;
import com.sqx.app.referral.user.service.ReferralUserCommissionService;
import com.sqx.app.welfare.support.WelfareTaskTrigger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

@Slf4j
@Service
public class MallOrderPayHandler implements PayBusinessHandler {

    private static final int DELIVERY_CABINET = 2;
    private static final int SOURCE_MALL = 1;

    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IMallOrderLogService iMallOrderLogService;
    @Resource
    private IMallGoodsService iMallGoodsService;
    @Resource
    private ICabinetItemService iCabinetItemService;
    @Resource
    private CouponService couponService;
    @Resource
    private WelfareTaskTrigger welfareTaskTrigger;
    @Resource
    private InviteRewardTrigger inviteRewardTrigger;
    @Resource
    private ReferralUserCommissionService referralUserCommissionService;
    @Resource
    private MallOrderRefundSupport mallOrderRefundSupport;
    @Resource
    private AppInboxNotifier appInboxNotifier;

    @Override
    public BusinessType businessType() {
        return BusinessType.MALL_ORDER;
    }

    @Override
    public boolean supports(String orderNo) {
        MallOrder order = iMallOrderService.getByOrderNo(orderNo);
        return order != null;
    }

    @Override
    public void validateBeforePay(BusinessParam param) {
        MallOrder order = iMallOrderService.getByOrderNo(param.getOrderNo());
        if (order == null) {
            throw new com.sqx.common.core.exception.BizException(AppError.MALL_ORDER_NOT_FOUND);
        }
        if (param.getUserId() != null && !Objects.equals(order.getUserId(), param.getUserId())) {
            throw new com.sqx.common.core.exception.BizException("无权支付该订单");
        }
        if (!Objects.equals(order.getStatus(), MallOrderStatus.WAIT_PAY.getCode())) {
            throw new com.sqx.common.core.exception.BizException(AppError.MALL_ORDER_STATUS_ERROR);
        }
        if (order.getPayAmount() == null) {
            throw new com.sqx.common.core.exception.BizException("订单金额异常");
        }
        if (param.getAmount() != null && order.getPayAmount() != null) {
            BigDecimal orderAmount = order.getPayAmount().setScale(2, RoundingMode.HALF_UP);
            BigDecimal paramAmount = param.getAmount().setScale(2, RoundingMode.HALF_UP);
            if (orderAmount.compareTo(paramAmount) != 0) {
                throw new com.sqx.common.core.exception.BizException("订单金额不一致");
            }
        }
        validateCouponBeforePay(order, param.getUserId());
    }

    private void validateCouponBeforePay(MallOrder order, Long userId) {
        BigDecimal couponAmount = BigDecimal.ZERO;
        if (order.getCouponId() != null) {
            if (userId == null) {
                throw new com.sqx.common.core.exception.BizException("请先登录");
            }
            UserCoupon coupon = couponService.validateForOrder(userId, order.getCouponId(), order.getGoodsAmount());
            if (coupon == null) {
                throw new com.sqx.common.core.exception.BizException(AppError.COUPON_NOT_AVAILABLE);
            }
            couponAmount = coupon.getAmount();
        }
        BigDecimal expectedPay = MallOrderAmountCalculator.calcPayAmount(
                order.getGoodsAmount(), order.getFreightAmount(), couponAmount, order.getPlusCoinDeduct());
        if (order.getPayAmount() == null) {
            throw new com.sqx.common.core.exception.BizException("优惠券抵扣金额已变化，请重新下单");
        }
        BigDecimal actualPay = order.getPayAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal expected = expectedPay.setScale(2, RoundingMode.HALF_UP);
        if (actualPay.compareTo(expected) != 0) {
            throw new com.sqx.common.core.exception.BizException("优惠券抵扣金额已变化，请重新下单");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onPaymentSuccess(String channel, String orderNo, String tradeNo) {
        MallOrder order = iMallOrderService.getByOrderNo(orderNo);
        if (order == null) {
            log.warn("商城订单不存在: {}", orderNo);
            return;
        }
        if (Objects.equals(order.getStatus(), MallOrderStatus.CANCELLED.getCode())) {
            order.setPayType(channel);
            order.setPayTime(LocalDateTime.now());
            order.setTransactionId(tradeNo);
            mallOrderRefundSupport.refundPaidOrder(order, "支付成功时订单已取消，原路退款");
            order.setStatus(MallOrderStatus.REFUNDED.getCode());
            iMallOrderService.updateById(order);
            savePayLog(order, MallOrderStatus.CANCELLED.getCode(), MallOrderStatus.REFUNDED.getCode(),
                    "支付成功时订单已取消，原路退款");
            log.warn("商城订单支付回调时订单已取消，已触发退款: {}", orderNo);
            return;
        }
        if (!Objects.equals(order.getStatus(), MallOrderStatus.WAIT_PAY.getCode())) {
            log.info("商城订单已处理，幂等跳过: {}", orderNo);
            return;
        }

        int toStatus = Objects.equals(order.getDeliveryType(), DELIVERY_CABINET)
                ? MallOrderStatus.COMPLETED.getCode()
                : MallOrderStatus.WAIT_SHIP.getCode();

        order.setStatus(toStatus);
        order.setPayType(channel);
        order.setPayTime(LocalDateTime.now());
        order.setTransactionId(tradeNo);
        if (Objects.equals(toStatus, MallOrderStatus.COMPLETED.getCode())) {
            order.setFinishTime(LocalDateTime.now());
        }
        iMallOrderService.updateById(order);

        savePayLog(order, MallOrderStatus.WAIT_PAY.getCode(), toStatus, "支付成功");

        deductStock(order);
        couponService.redeem(order.getCouponId(), order.getId());

        if (Objects.equals(order.getDeliveryType(), DELIVERY_CABINET)) {
            addToCabinet(order);
        }
        triggerMallOrderTasks(order);
        notifyMallOrderPaid(order);
        if (Objects.equals(toStatus, MallOrderStatus.COMPLETED.getCode())) {
            try {
                referralUserCommissionService.saveUserCommission(order.getId());
            } catch (Exception e) {
                log.error("商城订单邀请分佣失败，不影响支付结果: orderNo={}", orderNo, e);
            }
        }
    }

    private void notifyMallOrderPaid(MallOrder order) {
        appInboxNotifier.notifyUser(
                order.getUserId(),
                "商城订单支付成功",
                String.format("订单 %s 已支付成功，请耐心等待发货。", order.getOrderNo()),
                "/my/order/detail?id=" + order.getId(),
                order.getId());
    }

    private void triggerMallOrderTasks(MallOrder order) {
        long paidCount = iMallOrderService.count(new LambdaQueryWrapper<MallOrder>()
                .eq(MallOrder::getUserId, order.getUserId())
                .ne(MallOrder::getStatus, MallOrderStatus.WAIT_PAY.getCode()));
        if (paidCount <= 1) {
            welfareTaskTrigger.onFirstMallOrder(order.getUserId());
            inviteRewardTrigger.onFirstMallOrder(order.getUserId(), order.getId());
        }
        welfareTaskTrigger.onMallOrderPaid(order.getUserId());
    }

    @Override
    public void onPaymentFailed(String channel, String orderNo, String tradeNo) {
        log.info("商城订单支付失败: orderNo={}", orderNo);
    }

    private void deductStock(MallOrder order) {
        boolean updated = iMallGoodsService.update(new LambdaUpdateWrapper<MallGoods>()
                .eq(MallGoods::getId, order.getGoodsId())
                .ge(MallGoods::getStock, order.getQuantity())
                .setSql("stock = stock - " + order.getQuantity() + ", sales = sales + " + order.getQuantity()));
        if (!updated) {
            throw new com.sqx.common.core.exception.BizException(AppError.STOCK_NOT_ENOUGH);
        }
    }

    private void addToCabinet(MallOrder order) {
        CabinetItem item = new CabinetItem();
        item.setUserId(order.getUserId());
        item.setName(order.getGoodsName());
        item.setImageUrl(order.getGoodsImage());
        item.setGoodsType(1);
        item.setSource(SOURCE_MALL);
        item.setSourceOrderId(order.getId());
        item.setStatus(0);
        iCabinetItemService.save(item);
    }

    private void savePayLog(MallOrder order, int fromStatus, int toStatus, String remark) {
        MallOrderLog logEntry = new MallOrderLog();
        logEntry.setOrderId(order.getId());
        logEntry.setOrderNo(order.getOrderNo());
        logEntry.setFromStatus(fromStatus);
        logEntry.setToStatus(toStatus);
        logEntry.setRemark(remark);
        iMallOrderLogService.save(logEntry);
    }
}
