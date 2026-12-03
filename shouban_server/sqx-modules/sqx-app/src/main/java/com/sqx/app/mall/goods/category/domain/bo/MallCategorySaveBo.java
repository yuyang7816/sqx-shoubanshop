package com.sqx.app.mall.goods.category.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class MallCategorySaveBo {

    @NotBlank(message = "分类名称不能为空")
    @Schema(description = "分类名称")
    private String name;

    @NotBlank(message = "分类编码不能为空")
    @Schema(description = "分类编码")
    private String code;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0隐藏 1展示")
    private Integer status;
}
