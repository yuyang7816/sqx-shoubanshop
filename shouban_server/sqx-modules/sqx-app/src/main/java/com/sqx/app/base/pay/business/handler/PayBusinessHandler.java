package com.sqx.app.base.pay.business.handler;

import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.enums.BusinessType;

public interface PayBusinessHandler {

    BusinessType businessType();

    boolean supports(String orderNo);

    void validateBeforePay(BusinessParam param);

    void onPaymentSuccess(String channel, String orderNo, String tradeNo);

    void onPaymentFailed(String channel, String orderNo, String tradeNo);
}
