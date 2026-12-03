package com.sqx.app.mall.goods.dimension.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class MallDimensionInfoBo {

    @NotNull(message = "尺寸ID不能为空")
    @Schema(description = "尺寸 ID")
    private Long id;
}
