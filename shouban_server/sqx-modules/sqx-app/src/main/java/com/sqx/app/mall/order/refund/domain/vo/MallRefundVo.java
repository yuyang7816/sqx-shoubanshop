package com.sqx.app.mall.order.refund.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "商城售后申请")
public class MallRefundVo {

    @Schema(description = "售后 ID")
    private Long id;

    @Schema(description = "售后单号")
    private String refundNo;

    @Schema(description = "商城订单 ID")
    private Long orderId;

    @Schema(description = "商城订单号")
    private String orderNo;

    @Schema(description = "申请用户 ID")
    private Long userId;

    @Schema(description = "用户昵称（管理端）")
    private String userName;

    @Schema(description = "用户手机号（管理端）")
    private String userPhone;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "申请退款金额")
    private BigDecimal refundAmount;

    @Schema(description = "uniapp 列表展示金额字段")
    private BigDecimal amount;

    @Schema(description = "售后原因")
    private String reason;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "凭证图片 path 列表")
    private List<String> imageUrls;

    @Schema(description = "申请前订单状态")
    private Integer orderStatusBefore;

    @Schema(description = "申请前订单状态中文")
    private String orderStatusBeforeText;

    @Schema(description = "是否未发货自动处理")
    private Boolean autoProcessed;

    @Schema(description = "是否需要管理端审核（已发货/已完成申请）")
    private Boolean needAdminAudit;

    @Schema(description = "0待审核 1已同意 2已拒绝 3已退款")
    private Integer status;

    @Schema(description = "状态中文")
    private String statusText;

    @Schema(description = "审核备注")
    private String auditRemark;

    @Schema(description = "审核时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    @Schema(description = "退款完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime refundTime;

    @Schema(description = "申请时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "商品图片（关联订单）")
    private String goodsImage;

    @Schema(description = "商品单价（关联订单）")
    private BigDecimal price;

    @Schema(description = "购买数量（关联订单）")
    private Integer quantity;

    @Schema(description = "商品金额（关联订单）")
    private BigDecimal goodsAmount;

    @Schema(description = "运费（关联订单）")
    private BigDecimal freightAmount;

    @Schema(description = "优惠券抵扣（关联订单）")
    private BigDecimal couponAmount;

    @Schema(description = "实付金额（关联订单）")
    private BigDecimal payAmount;

    @Schema(description = "配送方式 1快递 2入赏袋（关联订单）")
    private Integer deliveryType;

    @Schema(description = "收货地址快照（关联订单）")
    private String addressSnapshot;

    @Schema(description = "物流公司（关联订单）")
    private String expressCompany;

    @Schema(description = "物流单号（关联订单）")
    private String expressNo;

    @Schema(description = "当前订单状态（关联订单）")
    private Integer orderStatus;

    @Schema(description = "当前订单状态中文（关联订单）")
    private String orderStatusText;

    @Schema(description = "支付方式（关联订单）")
    private String payType;

    @Schema(description = "支付时间（关联订单）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;

    @Schema(description = "发货时间（关联订单）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime shipTime;

    @Schema(description = "是否可查看物流（关联订单已发货且有物流单号）")
    private Boolean canViewLogistics;
}
