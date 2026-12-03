package com.sqx.app.prize.plus.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PrizePlusPackVo {
    private Long id;
    private String name;
    private String imageUrl;
    /** 详情页顶部轮播背景图 */
    private String bgImageUrl;
    private BigDecimal priceSingle;
    private BigDecimal priceFive;
    private BigDecimal priceTen;
    /** 0普通 1福利专享(PLUS币+现金) */
    private Integer packType;
    /** 福利套系每抽消耗 PLUS 币 */
    private Integer plusCoinCost;
    /** 上下架状态：0下架 1上架 */
    private Integer status;
    /** 排序权重 */
    private Integer sort;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<PrizePlusItemVo> items;
    /** 剩余可抽次数；全部赏品 stock 为 null 时为 null 表示不限 */
    private Integer remainTotal;
    /** 抽数档位（小程序端仅返回 visible=1） */
    private List<PrizePlusDrawTierVo> drawTiers;
}
