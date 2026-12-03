package com.sqx.app.prize.fan.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PrizeFanPackVo {
    private Long id;
    private String name;
    private String imageUrl;
    private Integer boxCount;
    private BigDecimal priceSingle;
    /** ALL档解锁所需累计抽数 */
    private Integer allUnlockDraws;
    /** 上下架状态：0下架 1上架 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    /** 抽数档位 */
    private List<PrizeFanDrawTierVo> drawTiers;
    /** 管理端详情：箱列表面板 */
    private List<PrizeFanBoxVo> boxes;
}
