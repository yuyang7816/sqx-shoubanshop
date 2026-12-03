package com.sqx.app.prize.fan.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PrizeFanItemVo {
    private Long id;
    private Long boxId;
    /** 所属套系名称（管理端展示） */
    private String packName;
    /** 箱序号（管理端展示） */
    private Integer boxNo;
    private String grade;
    private String name;
    private String imageUrl;
    private Integer totalQty;
    private Integer remainQty;
    private Integer isGift;
}
