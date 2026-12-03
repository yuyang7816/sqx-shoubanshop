package com.sqx.app.mall.order.refund.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_mall_refund")
public class MallRefund implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /** 售后单号 */
    private String refundNo;
    /** 商城订单 ID */
    private Long orderId;
    /** 商城订单号 */
    private String orderNo;
    /** 申请用户 ID */
    private Long userId;
    /** 商品名称快照 */
    private String goodsName;
    /** 申请退款金额 */
    private BigDecimal refundAmount;
    /** 售后原因 */
    private String reason;
    /** 问题描述 */
    private String description;
    /** 凭证图片 JSON 数组 */
    private String imageUrls;
    /** 申请前订单状态 */
    private Integer orderStatusBefore;
    /** 0待审核 1已同意 2已拒绝 3已退款 */
    private Integer status;
    /** 审核备注 */
    private String auditRemark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime refundTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
