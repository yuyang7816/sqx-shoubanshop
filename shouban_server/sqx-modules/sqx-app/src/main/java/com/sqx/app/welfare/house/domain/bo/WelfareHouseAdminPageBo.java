package com.sqx.app.welfare.house.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class WelfareHouseAdminPageBo extends PageParam {
    /** 赏屋名称（模糊匹配） */
    private String name;
    /** 1官方 2玩家 */
    private Integer houseType;
    /** 0草稿 1进行中 2已结束 */
    private Integer status;
}
