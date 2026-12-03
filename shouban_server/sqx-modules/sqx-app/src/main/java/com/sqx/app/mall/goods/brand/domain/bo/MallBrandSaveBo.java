package com.sqx.app.mall.goods.brand.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class MallBrandSaveBo {

    @NotBlank(message = "品牌名称不能为空")
    @Schema(description = "品牌名称")
    private String name;

    @Schema(description = "品牌 Logo")
    private String logoUrl;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0停用 1启用")
    private Integer status;
}
