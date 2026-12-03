package com.sqx.app.welfare.house.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class WelfareHouseJoinBo {
    @NotNull(message = "赏屋ID不能为空")
    private Long houseId;
    /** 房间密码，需密码赏屋加入时必填 */
    private String roomPassword;
}
