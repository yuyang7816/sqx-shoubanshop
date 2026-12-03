package com.sqx.app.welfare.task.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class WelfareTaskReportBo {
    @NotBlank(message = "任务编码不能为空")
    private String taskCode;
}
