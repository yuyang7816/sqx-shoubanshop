package com.sqx.app.account.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CancelAccountInfoBo {

    @NotNull(message = "申请ID不能为空")
    @Schema(description = "注销申请 ID")
    private Long id;
}
