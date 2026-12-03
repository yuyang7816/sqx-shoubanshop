package com.sqx.app.welfare.cdk.domain.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class WelfareCdkAdminUpdateBo extends WelfareCdkAdminSaveBo {
    @NotNull(message = "CDK ID不能为空")
    private Long id;
}
