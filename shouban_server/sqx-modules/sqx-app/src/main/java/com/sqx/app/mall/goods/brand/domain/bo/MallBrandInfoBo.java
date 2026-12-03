package com.sqx.app.mall.goods.brand.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class MallBrandInfoBo {

    @NotNull(message = "品牌ID不能为空")
    @Schema(description = "品牌 ID")
    private Long id;
}
