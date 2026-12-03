package com.sqx.app.welfare.house.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class WelfareHouseAdminSaveBo {
    @NotBlank(message = "赏屋名称不能为空")
    private String name;
    private String intro;
    /** 0草稿 1进行中，默认进行中 */
    private Integer status;
    @NotEmpty(message = "请配置赏屋奖品")
    private List<WelfareHousePrizeItemBo> prizes;
}
