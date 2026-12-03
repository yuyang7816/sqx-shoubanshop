package com.sqx.app.mall.order.enums;

import lombok.Getter;

@Getter
public enum MallOrderStatus {
    WAIT_PAY(0, "待支付"),
    WAIT_SHIP(1, "待发货"),
    SHIPPED(2, "已发货"),
    COMPLETED(3, "已完成"),
    CANCELLED(4, "已取消"),
    AFTER_SALE(5, "售后中"),
    REFUNDED(6, "已退款");

    private final int code;
    private final String desc;

    MallOrderStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String descOf(Integer status) {
        if (status == null) {
            return "";
        }
        for (MallOrderStatus value : values()) {
            if (value.code == status) {
                return value.desc;
            }
        }
        return "未知";
    }
}
