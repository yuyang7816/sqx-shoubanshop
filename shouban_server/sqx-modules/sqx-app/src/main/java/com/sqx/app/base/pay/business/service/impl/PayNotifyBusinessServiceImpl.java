package com.sqx.app.base.pay.business.service.impl;

import com.sqx.app.base.pay.business.handler.PayBusinessHandler;
import com.sqx.common.pay.notify.IPayNotifyBusinessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class PayNotifyBusinessServiceImpl implements IPayNotifyBusinessService {

    @Resource
    private List<PayBusinessHandler> payBusinessHandlers;

    @Override
    public void onPaymentSuccess(String channel, String outTradeNo, String tradeNo) {
        PayBusinessHandler handler = resolveHandler(outTradeNo);
        if (handler == null) {
            log.warn("未找到支付回调处理器: {}", outTradeNo);
            return;
        }
        handler.onPaymentSuccess(channel, outTradeNo, tradeNo);
    }

    @Override
    public void onPaymentFailed(String channel, String outTradeNo, String tradeNo) {
        PayBusinessHandler handler = resolveHandler(outTradeNo);
        if (handler == null) {
            log.warn("未找到支付失败回调处理器: {}", outTradeNo);
            return;
        }
        handler.onPaymentFailed(channel, outTradeNo, tradeNo);
    }

    private PayBusinessHandler resolveHandler(String orderNo) {
        for (PayBusinessHandler handler : payBusinessHandlers) {
            if (handler.supports(orderNo)) {
                return handler;
            }
        }
        return null;
    }
}
