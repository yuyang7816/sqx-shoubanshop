package com.sqx.app.prize.record.enums;

import lombok.Getter;

/**
 * 中奖记录来源：1PLUS 2一番赏 3赏屋 4转盘
 */
@Getter
public enum WinRecordSource {
    PLUS(1, "PLUS赏"),
    FAN(2, "一番赏"),
    HOUSE(3, "赏屋"),
    TURNTABLE(4, "转盘");

    private final int code;
    private final String desc;

    WinRecordSource(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static WinRecordSource fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (WinRecordSource source : values()) {
            if (source.code == code) {
                return source;
            }
        }
        return null;
    }
}
