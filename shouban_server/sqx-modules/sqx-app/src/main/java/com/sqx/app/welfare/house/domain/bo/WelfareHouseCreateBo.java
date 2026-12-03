package com.sqx.app.welfare.house.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class WelfareHouseCreateBo {
    @NotBlank(message = "赏屋名称不能为空")
    private String name;
    private String intro;
    /** 1无密码 2需密码 */
    private Integer roomType;
    /** 房间密码，roomType=2 时必填 */
    private String roomPassword;
    /** 1定时开奖 2手动开奖 */
    private Integer openType;
    /** 定时开奖时间，格式 yyyy-MM-dd HH:mm */
    private String drawTime;
    @NotEmpty(message = "请选择魔王柜赏品")
    private List<Long> demonItemIds;
}
