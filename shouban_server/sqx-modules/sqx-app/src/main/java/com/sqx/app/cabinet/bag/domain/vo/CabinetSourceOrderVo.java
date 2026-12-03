package com.sqx.app.cabinet.bag.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 赏袋赏品关联的来源订单摘要
 */
@Data
public class CabinetSourceOrderVo {

    private Long orderId;

    private String orderNo;

    /** 订单类型中文，如商城订单、PLUS赏订单 */
    private String orderType;

    /** 商品/奖品名称 */
    private String title;

    private Integer quantity;

    private BigDecimal payAmount;

    private Integer status;

    private String statusText;

    private String payType;

    /** 商城订单配送方式：1快递 2赏袋 */
    private Integer deliveryType;

    private String deliveryTypeText;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
