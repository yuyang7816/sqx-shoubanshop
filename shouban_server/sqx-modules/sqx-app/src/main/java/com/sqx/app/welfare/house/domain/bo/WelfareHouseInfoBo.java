package com.sqx.app.welfare.house.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class WelfareHouseInfoBo {
    @NotNull(message = "赏屋ID不能为空")
    private Long id;
}
