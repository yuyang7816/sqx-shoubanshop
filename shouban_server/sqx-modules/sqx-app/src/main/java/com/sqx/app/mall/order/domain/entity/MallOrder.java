package com.sqx.app.mall.order.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_mall_order")
public class MallOrder implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long goodsId;
    private String goodsName;
    private String goodsImage;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal goodsAmount;
    private BigDecimal freightAmount;
    /** 本单消耗 PLUS 币数量 */
    private BigDecimal plusCoinUsed;
    /** PLUS 币抵扣金额 */
    private BigDecimal plusCoinDeduct;
    private BigDecimal couponAmount;
    private BigDecimal payAmount;
    private Long couponId;
    private Integer deliveryType;
    private String addressSnapshot;
    private String remark;
    private String payType;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime shipTime;
    /** 物流公司 */
    private String expressCompany;
    /** 物流单号 */
    private String expressNo;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime finishTime;
    /** 用户提醒发货次数 */
    private Integer shipRemindCount;
    /** 最近提醒发货时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime shipRemindTime;
    private String transactionId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
