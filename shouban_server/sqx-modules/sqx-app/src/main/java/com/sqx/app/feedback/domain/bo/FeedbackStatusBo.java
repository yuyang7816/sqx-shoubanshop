package com.sqx.app.feedback.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class FeedbackStatusBo {

    @NotNull(message = "反馈ID不能为空")
    @Schema(description = "反馈 ID")
    private Long id;

    @NotNull(message = "处理状态不能为空")
    @Schema(description = "处理状态：0待处理 1已处理")
    private Integer status;
}
