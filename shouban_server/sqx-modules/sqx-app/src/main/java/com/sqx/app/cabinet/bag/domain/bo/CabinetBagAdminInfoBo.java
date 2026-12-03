package com.sqx.app.cabinet.bag.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CabinetBagAdminInfoBo {

    @NotNull(message = "赏袋ID不能为空")
    private Long id;
}
