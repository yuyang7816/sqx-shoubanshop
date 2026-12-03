package com.sqx.app.mall.order.refund.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class MallRefundApplyBo {

    @NotNull(message = "订单 ID 不能为空")
    @Schema(description = "商城订单 ID")
    private Long orderId;

    @NotBlank(message = "售后原因不能为空")
    @Schema(description = "售后原因，如：质量问题/发错货/不想要了")
    private String reason;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "凭证图片 path 列表（File Upload 组件上传）")
    private List<String> imageUrls;
}
