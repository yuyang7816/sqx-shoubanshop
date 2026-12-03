package com.sqx.app.mall.order.refund.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MallRefundPageBo extends PageParam {

    @Schema(description = "售后状态：0待审核 1已同意 2已拒绝 3已退款")
    private Integer status;
}
