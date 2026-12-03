package com.sqx.app.help.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class HelpCategoryPageBo extends PageParam {

    @Schema(description = "分类名称（模糊筛选）")
    private String name;
}
