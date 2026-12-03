package com.sqx.app.mall.goods.dimension.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class MallDimensionSaveBo {

    @NotBlank(message = "尺寸描述不能为空")
    @Schema(description = "尺寸描述")
    private String name;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0停用 1启用")
    private Integer status;
}
