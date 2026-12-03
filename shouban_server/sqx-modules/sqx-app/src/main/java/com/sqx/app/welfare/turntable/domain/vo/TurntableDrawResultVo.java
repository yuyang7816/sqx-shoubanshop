package com.sqx.app.welfare.turntable.domain.vo;

import lombok.Data;

@Data
public class TurntableDrawResultVo {
    private Integer index;
    private TurntablePrizeVo prize;
    /** 抽奖后剩余次数 */
    private Long remainingChance;
}
