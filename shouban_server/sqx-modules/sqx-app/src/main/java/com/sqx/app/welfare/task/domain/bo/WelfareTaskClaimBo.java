package com.sqx.app.welfare.task.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class WelfareTaskClaimBo {
    @NotNull(message = "任务ID不能为空")
    private Long taskId;
}
