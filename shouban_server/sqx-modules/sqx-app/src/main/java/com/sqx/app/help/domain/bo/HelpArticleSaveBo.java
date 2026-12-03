package com.sqx.app.help.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class HelpArticleSaveBo {

    @NotNull(message = "分类ID不能为空")
    @Schema(description = "所属分类 ID")
    private Long categoryId;

    @NotBlank(message = "文章标题不能为空")
    @Schema(description = "文章标题")
    private String title;

    @NotBlank(message = "文章内容不能为空")
    @Schema(description = "富文本正文")
    private String content;

    @Schema(description = "排序权重")
    private Integer sort;
}
