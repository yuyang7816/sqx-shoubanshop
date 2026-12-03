package com.sqx.app.prize.draw.enums;

import lombok.Getter;

@Getter
public enum DrawResultChoice {
    PENDING(0, "未选择"),
    BUY(1, "购买领取"),
    SKIP(2, "不购买入魔王柜");

    private final int code;
    private final String desc;

    DrawResultChoice(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
