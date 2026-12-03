package com.sqx.app.coupon.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class CouponTemplatePageBo extends PageParam {
    /** 券名称（模糊筛选） */
    private String name;
    /** 状态：0停用 1启用 */
    private Integer status;
}
