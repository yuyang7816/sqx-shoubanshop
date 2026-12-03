package com.sqx.app.cabinet.bag.enums;

import lombok.Getter;

/**
 * 赏袋赏品来源：1商城入袋 2PLUS 3一番赏 4赏屋
 */
@Getter
public enum CabinetItemSource {
    MALL(1, "商城入袋"),
    PLUS(2, "PLUS赏"),
    FAN(3, "一番赏"),
    HOUSE(4, "赏屋");

    private final int code;
    private final String desc;

    CabinetItemSource(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static CabinetItemSource fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CabinetItemSource source : values()) {
            if (source.code == code) {
                return source;
            }
        }
        return null;
    }
}
