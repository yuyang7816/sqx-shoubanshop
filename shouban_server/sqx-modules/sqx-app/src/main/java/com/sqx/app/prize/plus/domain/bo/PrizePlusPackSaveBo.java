package com.sqx.app.prize.plus.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class PrizePlusPackSaveBo {
    @NotBlank(message = "套系名称不能为空")
    private String name;
    private String imageUrl;
    /** 详情页顶部轮播背景图 */
    private String bgImageUrl;
    @NotNull(message = "单抽价格不能为空")
    private BigDecimal priceSingle;
    private BigDecimal priceFive;
    private BigDecimal priceTen;
    /** 0普通 1福利专享(PLUS币+现金) */
    private Integer packType;
    /** 福利套系每抽消耗 PLUS 币 */
    private Integer plusCoinCost;
    private Integer sort;
}
