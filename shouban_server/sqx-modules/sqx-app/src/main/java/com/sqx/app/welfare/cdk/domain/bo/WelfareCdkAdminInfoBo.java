package com.sqx.app.welfare.cdk.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class WelfareCdkAdminInfoBo {
    @NotNull(message = "CDK ID不能为空")
    private Long id;
}
