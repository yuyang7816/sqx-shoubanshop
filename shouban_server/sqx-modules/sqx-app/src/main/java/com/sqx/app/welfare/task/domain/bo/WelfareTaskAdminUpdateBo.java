package com.sqx.app.welfare.task.domain.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class WelfareTaskAdminUpdateBo extends WelfareTaskAdminSaveBo {
    @NotNull(message = "任务ID不能为空")
    private Long id;
}
