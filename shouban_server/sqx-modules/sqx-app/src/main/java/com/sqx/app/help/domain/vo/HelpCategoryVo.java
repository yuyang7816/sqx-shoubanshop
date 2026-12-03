package com.sqx.app.help.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "帮助分类（含文章列表）")
public class HelpCategoryVo {
    @Schema(description = "分类 ID")
    private Long id;
    @Schema(description = "分类名称")
    private String name;
    @Schema(description = "分类下文章摘要列表")
    private List<HelpArticleBriefVo> articleList;
}
