package com.sqx.app.welfare.task.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class WelfareTaskAdminSaveBo {
    @NotBlank(message = "任务标题不能为空")
    private String title;
    private String iconUrl;
    private String description;
    @NotBlank(message = "任务编码不能为空")
    private String taskCode;
    @NotNull(message = "奖励类型不能为空")
    private Integer rewardType;
    @NotBlank(message = "奖励数值不能为空")
    private String rewardValue;
    /** 每日可完成次数上限，默认 1 */
    private Integer dailyLimit;
    /** 1超神 2秋之日常 3每周 */
    @NotNull(message = "任务类型不能为空")
    private Integer category;
    private Integer sortOrder;
}
