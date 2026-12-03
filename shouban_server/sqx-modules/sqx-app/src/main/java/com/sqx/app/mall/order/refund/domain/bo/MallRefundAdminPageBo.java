package com.sqx.app.mall.order.refund.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MallRefundAdminPageBo extends PageParam {

    @Schema(description = "售后单号（精确）")
    private String refundNo;

    @Schema(description = "商城订单号（精确）")
    private String orderNo;

    @Schema(description = "商品名称（模糊）")
    private String goodsName;

    @Schema(description = "用户手机号（精确）")
    private String userPhone;

    @Schema(description = "0待审核 1已同意 2已拒绝 3已退款")
    private Integer status;
}
