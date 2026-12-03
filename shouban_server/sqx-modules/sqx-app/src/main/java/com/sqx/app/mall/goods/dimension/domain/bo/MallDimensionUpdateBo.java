package com.sqx.app.mall.goods.dimension.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class MallDimensionUpdateBo extends MallDimensionSaveBo {

    @NotNull(message = "尺寸ID不能为空")
    @Schema(description = "尺寸 ID")
    private Long id;
}
