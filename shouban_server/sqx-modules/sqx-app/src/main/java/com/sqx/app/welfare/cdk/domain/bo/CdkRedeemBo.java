package com.sqx.app.welfare.cdk.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CdkRedeemBo {
    @NotBlank(message = "兑换码不能为空")
    private String code;
}
