package com.sqx.app.prize.draw.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_draw_order")
public class DrawOrder implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Integer drawType;
    private Long packId;
    private Long boxId;
    private Integer drawCount;
    /** 订单原价（现金部分） */
    private BigDecimal originalAmount;
    /** 本单消耗 PLUS 币数量 */
    private BigDecimal plusCoinUsed;
    /** PLUS 币抵扣现金金额 */
    private BigDecimal plusCoinDeduct;
    /** 优惠券ID */
    private Long couponId;
    /** 优惠券抵扣金额 */
    private BigDecimal couponAmount;
    private BigDecimal payAmount;
    private String payType;
    private LocalDateTime payTime;
    private Integer status;
    private String transactionId;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
