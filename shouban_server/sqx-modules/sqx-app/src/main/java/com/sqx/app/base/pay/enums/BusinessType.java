package com.sqx.app.base.pay.enums;

import com.sqx.common.core.exception.BizException;

import java.util.Objects;

/**
 * @author chengming
 * @since 2025/4/21
 * 支付业务类型
 */
public enum BusinessType {
    MALL_ORDER("mall_order", "商城订单"),
    DRAW_ORDER("draw_order", "抽奖订单"),
    DELIVERY_FREIGHT("delivery_freight", "赏袋发货运费"),
    WALLET_RECHARGE("wallet_recharge", "余额充值")
    ;

    private final String code;
    private final String desc;

    BusinessType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static BusinessType fromCode(String code) {
        for (BusinessType businessType : values()) {
            if (Objects.equals(businessType.getCode(), code)) {
                return businessType;
            }
        }

        throw new BizException("不支持的业务类型");
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
