package com.sqx.app.base.pay.business.service.impl;

import com.sqx.app.base.pay.business.handler.PayBusinessHandler;
import com.sqx.app.base.pay.business.service.BusinessService;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.common.core.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class BusinessServiceImpl implements BusinessService {

    @Resource
    private List<PayBusinessHandler> payBusinessHandlers;

    @Override
    public void process(BusinessParam param) {
        BusinessType type = BusinessType.fromCode(param.getBusinessType());
        PayBusinessHandler handler = payBusinessHandlers.stream()
                .filter(h -> h.businessType() == type)
                .findFirst()
                .orElseThrow(() -> new BizException("不支持的业务类型"));
        handler.validateBeforePay(param);
    }
}
