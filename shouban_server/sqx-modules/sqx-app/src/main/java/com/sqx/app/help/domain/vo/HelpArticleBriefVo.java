package com.sqx.app.help.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "帮助文章摘要")
public class HelpArticleBriefVo {
    @Schema(description = "文章 ID")
    private Long id;
    @Schema(description = "文章标题")
    private String title;
}
