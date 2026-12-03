package com.sqx.app.prize.fan.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PrizeFanDrawTierVo {
    private Long id;
    private Long packId;
    private Integer drawCount;
    private BigDecimal price;
    /** 0隐藏 1显示 */
    private Integer visible;
    private Integer sort;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
