package com.sqx.app.cabinet.delivery.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_delivery_apply")
public class DeliveryApply implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String applyNo;
    private String itemIds;
    private Integer itemCount;
    private BigDecimal freightAmount;
    /** 运费抵扣消耗PLUS币 */
    private BigDecimal plusCoinUsed;
    /** PLUS币抵扣运费金额 */
    private BigDecimal plusCoinDeduct;
    /** 优惠券ID */
    private Long couponId;
    /** 优惠券抵扣金额 */
    private BigDecimal couponAmount;
    /** 现金应付运费 */
    private BigDecimal cashPayAmount;
    /** 运费是否已支付确认：0否 1是 */
    private Integer freightPaid;
    private String addressSnapshot;
    /** 0待处理 1已发货 2已完成 */
    private Integer status;
    private LocalDateTime shipTime;
    /** 物流公司 */
    private String expressCompany;
    /** 物流单号 */
    private String expressNo;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
