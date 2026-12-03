package com.sqx.app.mall.goods.category.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MallCategoryPageBo extends PageParam {

    @Schema(description = "分类名称（模糊筛选）")
    private String name;

    @Schema(description = "状态：0隐藏 1展示")
    private Integer status;
}
