package com.sqx.app.base.pay.business.handler;

import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.cabinet.delivery.db.service.IDeliveryApplyService;
import com.sqx.app.cabinet.delivery.domain.entity.DeliveryApply;
import com.sqx.app.cabinet.delivery.service.impl.DeliveryServiceImpl;
import com.sqx.common.core.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@Slf4j
@Service
public class DeliveryFreightPayHandler implements PayBusinessHandler {

    @Resource
    private IDeliveryApplyService iDeliveryApplyService;
    @Resource
    private DeliveryServiceImpl deliveryService;

    @Override
    public BusinessType businessType() {
        return BusinessType.DELIVERY_FREIGHT;
    }

    @Override
    public boolean supports(String orderNo) {
        return iDeliveryApplyService.getByApplyNo(orderNo) != null;
    }

    @Override
    public void validateBeforePay(BusinessParam param) {
        DeliveryApply apply = iDeliveryApplyService.getByApplyNo(param.getOrderNo());
        if (apply == null) {
            throw new BizException(AppError.DELIVERY_APPLY_NOT_FOUND);
        }
        if (apply.getFreightAmount() == null || apply.getFreightAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new BizException(AppError.DELIVERY_FREIGHT_NOT_REQUIRED);
        }
        java.math.BigDecimal expected = apply.getCashPayAmount() != null ? apply.getCashPayAmount() : apply.getFreightAmount();
        if (param.getAmount() != null && expected.compareTo(param.getAmount()) != 0) {
            throw new BizException("运费金额不一致");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onPaymentSuccess(String channel, String orderNo, String tradeNo) {
        DeliveryApply apply = iDeliveryApplyService.getByApplyNo(orderNo);
        if (apply == null) {
            log.warn("发货申请不存在: {}", orderNo);
            return;
        }
        deliveryService.confirmFreightPaid(orderNo);
        log.info("赏袋发货运费支付成功: applyNo={}, channel={}", orderNo, channel);
    }

    @Override
    public void onPaymentFailed(String channel, String orderNo, String tradeNo) {
        log.info("赏袋发货运费支付失败: applyNo={}", orderNo);
    }
}
