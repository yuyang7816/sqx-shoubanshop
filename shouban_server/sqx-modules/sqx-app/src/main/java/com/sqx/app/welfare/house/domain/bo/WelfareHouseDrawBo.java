package com.sqx.app.welfare.house.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class WelfareHouseDrawBo {
    @NotNull(message = "赏屋ID不能为空")
    private Long houseId;
}
