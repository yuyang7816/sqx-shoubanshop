package com.sqx.app.prize.draw.enums;

import lombok.Getter;

@Getter
public enum DrawType {
    PLUS(1, "PLUS赏"),
    FAN(2, "一番赏");

    private final int code;
    private final String desc;

    DrawType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static DrawType fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (DrawType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }
}
