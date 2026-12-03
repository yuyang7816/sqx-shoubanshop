package com.sqx.app.mall.goods.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 商城商品上下架
 */
@Data
public class MallGoodsShelfBo {

    @Schema(description = "商品ID")
    @NotNull(message = "商品ID不能为空")
    private Long id;

    @Schema(description = "上下架状态：0下架 1上架")
    @NotNull(message = "上下架状态不能为空")
    @Min(value = 0, message = "上下架状态只能为0或1")
    @Max(value = 1, message = "上下架状态只能为0或1")
    private Integer status;
}
