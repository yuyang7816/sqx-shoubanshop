package com.sqx.app.help.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class HelpArticlePageBo extends PageParam {

    @Schema(description = "文章标题（模糊筛选）")
    private String title;

    @Schema(description = "所属分类 ID")
    private Long categoryId;
}
