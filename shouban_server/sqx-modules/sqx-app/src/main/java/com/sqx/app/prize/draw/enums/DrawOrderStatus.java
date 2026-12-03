package com.sqx.app.prize.draw.enums;

import lombok.Getter;

@Getter
public enum DrawOrderStatus {
    WAIT_PAY(0, "待支付"),
    PAID(1, "已支付"),
    DRAWN(2, "已开奖"),
    CANCELLED(3, "已取消");

    private final int code;
    private final String desc;

    DrawOrderStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
