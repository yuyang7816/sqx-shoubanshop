package com.sqx.app.address.domain.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserAddressUpdateBo extends UserAddressSaveBo {

    @NotNull(message = "地址ID不能为空")
    private Long id;
}
