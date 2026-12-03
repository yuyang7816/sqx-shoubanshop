package com.sqx.app.coupon.domain.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class CouponTemplateUpdateBo extends CouponTemplateSaveBo {
    @NotNull(message = "券模板ID不能为空")
    private Long id;
    /** 状态：0停用 1启用 */
    private Integer status;
}
