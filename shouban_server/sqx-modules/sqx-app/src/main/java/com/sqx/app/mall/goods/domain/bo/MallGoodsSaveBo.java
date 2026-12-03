package com.sqx.app.mall.goods.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class MallGoodsSaveBo {
    @NotBlank(message = "商品名称不能为空")
    private String name;
    private String category;
    private String imageUrl;
    private String images;
    @NotNull(message = "价格不能为空")
    private BigDecimal price;
    private BigDecimal originPrice;
    private Integer stock;
    private Integer goodsType;
    private String tag;
    private String brand;
    private String dimensions;
    private BigDecimal releasePrice;
    private String detail;
    private String detailImages;
    private Integer sort;
    /** 单独基础运费（元），留空跟随全局 */
    private BigDecimal freightBase;
    /** 单独包邮门槛（元），留空跟随全局 */
    private BigDecimal freightFreeAmount;
}
