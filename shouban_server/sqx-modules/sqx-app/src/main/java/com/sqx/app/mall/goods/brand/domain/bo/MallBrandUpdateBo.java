package com.sqx.app.mall.goods.brand.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class MallBrandUpdateBo extends MallBrandSaveBo {

    @NotNull(message = "品牌ID不能为空")
    @Schema(description = "品牌 ID")
    private Long id;
}
