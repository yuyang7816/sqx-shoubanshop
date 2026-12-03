package com.sqx.app.feedback.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class FeedbackSaveBo {

    @Schema(description = "联系方式")
    private String contact;

    @Schema(description = "反馈正文（与 opinion 二选一）")
    private String content;

    @Schema(description = "uniapp 旧版反馈 JSON 字符串，含 content/score 等")
    private String opinion;
}
