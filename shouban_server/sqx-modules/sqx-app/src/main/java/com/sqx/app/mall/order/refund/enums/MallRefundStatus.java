package com.sqx.app.mall.order.refund.enums;

import lombok.Getter;

@Getter
public enum MallRefundStatus {
    PENDING(0, "待审核"),
    APPROVED(1, "已同意"),
    REJECTED(2, "已拒绝"),
    REFUNDED(3, "已退款");

    private final int code;
    private final String desc;

    MallRefundStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String descOf(Integer status) {
        if (status == null) {
            return "";
        }
        for (MallRefundStatus value : values()) {
            if (value.code == status) {
                return value.desc;
            }
        }
        return "未知";
    }
}
