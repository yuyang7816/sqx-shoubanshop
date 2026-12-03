package com.sqx.app.coupon.domain.bo;

import lombok.Data;

@Data
public class CouponListBo {
    /** 0可用 1已用 2过期 */
    private Integer status;
}
