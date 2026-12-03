package com.sqx.app.account.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CancelAccountProcessBo {

    @NotNull(message = "申请ID不能为空")
    @Schema(description = "注销申请 ID")
    private Long id;

    @NotNull(message = "处理状态不能为空")
    @Schema(description = "处理状态：1通过 2驳回")
    private Integer status;

    @Schema(description = "处理备注")
    private String remark;
}
