package com.sqx.app.welfare.cdk.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class WelfareCdkAdminSaveBo {
    @NotBlank(message = "兑换码不能为空")
    private String code;
    @NotNull(message = "奖励类型不能为空")
    private Integer rewardType;
    @NotBlank(message = "奖励数值不能为空")
    private String rewardValue;
    @NotNull(message = "发放总量不能为空")
    private Integer totalCount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    /** 状态：0停用 1启用，默认启用 */
    private Integer status;
}
