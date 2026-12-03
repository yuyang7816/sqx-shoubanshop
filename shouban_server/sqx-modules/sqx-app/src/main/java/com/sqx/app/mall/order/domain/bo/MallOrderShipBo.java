package com.sqx.app.mall.order.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class MallOrderShipBo {
    @NotNull(message = "订单ID不能为空")
    private Long id;
    /** 物流公司 */
    @NotBlank(message = "物流公司不能为空")
    private String expressCompany;
    /** 物流单号 */
    @NotBlank(message = "物流单号不能为空")
    private String expressNo;
}
