package com.sqx.app.cabinet.delivery.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class DeliveryApplyInfoBo {
    @NotNull(message = "申请ID不能为空")
    private Long id;
}
