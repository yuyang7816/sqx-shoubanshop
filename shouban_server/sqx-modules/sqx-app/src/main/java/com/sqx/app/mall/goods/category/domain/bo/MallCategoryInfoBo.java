package com.sqx.app.mall.goods.category.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class MallCategoryInfoBo {

    @NotNull(message = "分类ID不能为空")
    @Schema(description = "分类 ID")
    private Long id;
}
