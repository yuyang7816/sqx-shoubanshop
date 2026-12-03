package com.sqx.app.welfare.house.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class WelfareHousePageBo extends PageParam {
    /** official / player / ended / joined */
    private String type;
}
