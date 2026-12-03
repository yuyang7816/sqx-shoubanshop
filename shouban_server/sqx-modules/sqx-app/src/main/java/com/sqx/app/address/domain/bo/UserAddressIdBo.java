package com.sqx.app.address.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class UserAddressIdBo {

    @NotNull(message = "地址ID不能为空")
    @Schema(description = "地址ID")
    private Long id;
}
