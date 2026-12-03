package com.sqx.app.base.pay.business.handler;

import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.coupon.service.CouponService;
import com.sqx.app.prize.draw.db.service.IDrawOrderService;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;
import com.sqx.app.prize.draw.enums.DrawOrderStatus;
import com.sqx.app.prize.draw.enums.DrawType;
import com.sqx.app.prize.draw.service.DrawExecutionService;
import com.sqx.app.referral.support.InviteRewardTrigger;
import com.sqx.app.welfare.support.WelfareTaskTrigger;
import com.sqx.common.core.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Slf4j
@Service
public class DrawOrderPayHandler implements PayBusinessHandler {

    @Resource
    private IDrawOrderService iDrawOrderService;
    @Resource
    private DrawExecutionService drawExecutionService;
    @Resource
    private WelfareTaskTrigger welfareTaskTrigger;
    @Resource
    private InviteRewardTrigger inviteRewardTrigger;
    @Resource
    private CouponService couponService;

    @Override
    public BusinessType businessType() {
        return BusinessType.DRAW_ORDER;
    }

    @Override
    public boolean supports(String orderNo) {
        DrawOrder order = iDrawOrderService.getByOrderNo(orderNo);
        return order != null;
    }

    @Override
    public void validateBeforePay(BusinessParam param) {
        DrawOrder order = iDrawOrderService.getByOrderNo(param.getOrderNo());
        if (order == null) {
            throw new BizException(AppError.DRAW_ORDER_NOT_FOUND);
        }
        if (!Objects.equals(order.getStatus(), DrawOrderStatus.WAIT_PAY.getCode())) {
            throw new BizException(AppError.DRAW_ORDER_STATUS_ERROR);
        }
        if (param.getAmount() != null && order.getPayAmount().compareTo(param.getAmount()) != 0) {
            throw new BizException("订单金额不一致");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onPaymentSuccess(String channel, String orderNo, String tradeNo) {
        DrawOrder order = iDrawOrderService.getByOrderNo(orderNo);
        if (order == null) {
            log.warn("抽奖订单不存在: {}", orderNo);
            return;
        }
        if (!Objects.equals(order.getStatus(), DrawOrderStatus.WAIT_PAY.getCode())) {
            log.info("抽奖订单已处理，幂等跳过: {}", orderNo);
            return;
        }

        redeemCouponIfNeeded(order);

        order.setPayType(channel);
        order.setPayTime(LocalDateTime.now());
        order.setTransactionId(tradeNo);
        order.setStatus(DrawOrderStatus.DRAWN.getCode());
        iDrawOrderService.updateById(order);

        drawExecutionService.executeDraw(order);
        triggerPlusDrawTasks(order);
        if (Objects.equals(order.getDrawType(), DrawType.PLUS.getCode())) {
            inviteRewardTrigger.onPlusDrawPaid(order.getUserId(), order.getId());
        }
    }

    private void triggerPlusDrawTasks(DrawOrder order) {
        if (!Objects.equals(order.getDrawType(), DrawType.PLUS.getCode())) {
            return;
        }
        welfareTaskTrigger.onPlusDrawPaid(order.getUserId());
    }

    private void redeemCouponIfNeeded(DrawOrder order) {
        if (order == null || order.getCouponId() == null) {
            return;
        }
        if (order.getCouponAmount() == null || order.getCouponAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        couponService.redeem(order.getCouponId(), order.getId());
    }

    @Override
    public void onPaymentFailed(String channel, String orderNo, String tradeNo) {
        log.info("抽奖订单支付失败: orderNo={}", orderNo);
    }
}
