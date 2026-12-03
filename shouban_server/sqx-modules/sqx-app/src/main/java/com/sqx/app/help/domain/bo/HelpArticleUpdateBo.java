package com.sqx.app.help.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class HelpArticleUpdateBo extends HelpArticleSaveBo {

    @NotNull(message = "文章ID不能为空")
    @Schema(description = "文章 ID")
    private Long id;
}
