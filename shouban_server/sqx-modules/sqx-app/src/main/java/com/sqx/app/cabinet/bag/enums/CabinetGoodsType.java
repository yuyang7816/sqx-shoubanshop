package com.sqx.app.cabinet.bag.enums;

import lombok.Getter;

/**
 * 赏袋商品类型：1现货 2预售
 */
@Getter
public enum CabinetGoodsType {
    SPOT(1, "现货"),
    PRESALE(2, "预售");

    private final int code;
    private final String desc;

    CabinetGoodsType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static CabinetGoodsType fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CabinetGoodsType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }
}
