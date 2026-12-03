package com.sqx.app.welfare.house.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class WelfareHouseAdminUpdateBo {
    @NotNull(message = "赏屋ID不能为空")
    private Long id;
    private String name;
    private String intro;
    /** 0草稿 1进行中 */
    private Integer status;
}
