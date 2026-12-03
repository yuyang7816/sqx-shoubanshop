package com.sqx.app.welfare.turntable.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class WelfareTurntableAdminPageBo extends PageParam {
    /** 奖品名称（模糊筛选） */
    private String name;
    /** 奖品类型：1PLUS币 2优惠券 */
    private Integer prizeType;
    /** 转盘类型：1秋之 2超神 3每周 */
    private Integer turntableType;
}
