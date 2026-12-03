package com.sqx.common.sms.provider;

import com.sqx.common.sms.enums.SmsProviderEnum;
import lombok.extern.slf4j.Slf4j;

/**
 * 本地联调：仅打日志，不调用第三方短信平台。
 */
@Slf4j
public class MockSmsProvider implements ISmsProvider {

    @Override
    public String getProviderName() {
        return SmsProviderEnum.MOCK.getDesc();
    }

    @Override
    public void sendSms(String phone, String content) {
        log.info("[sms-mock] phone={} content={}", phone, content);
    }
}
