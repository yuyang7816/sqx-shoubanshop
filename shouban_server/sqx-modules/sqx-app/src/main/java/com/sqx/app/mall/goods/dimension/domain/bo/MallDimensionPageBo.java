package com.sqx.app.mall.goods.dimension.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MallDimensionPageBo extends PageParam {

    @Schema(description = "尺寸描述（模糊筛选）")
    private String name;

    @Schema(description = "状态：0停用 1启用")
    private Integer status;
}
