package com.sqx.app.coupon.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CouponReceiveBo {
    @NotNull(message = "券模板ID不能为空")
    private Long templateId;
}
