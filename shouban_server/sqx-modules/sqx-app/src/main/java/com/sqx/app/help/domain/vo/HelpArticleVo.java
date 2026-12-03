package com.sqx.app.help.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "帮助文章详情")
public class HelpArticleVo {
    @Schema(description = "文章 ID")
    private Long id;
    @Schema(description = "所属分类 ID")
    private Long categoryId;
    @Schema(description = "文章标题")
    private String title;
    @Schema(description = "富文本正文")
    private String content;
}
