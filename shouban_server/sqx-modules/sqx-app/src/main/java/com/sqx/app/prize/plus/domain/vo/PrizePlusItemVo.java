package com.sqx.app.prize.plus.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PrizePlusItemVo {
    private Long id;
    /** 所属套系ID */
    private Long packId;
    /** 所属套系名称（管理端展示） */
    private String packName;
    private String grade;
    private String name;
    private String imageUrl;
    /** 中奖概率（%） */
    private BigDecimal probability;
    /** 赏品类型：1现货 2预售 */
    private Integer goodsType;
    /** 库存（可选，null 表示不限） */
    private Integer stock;
}
