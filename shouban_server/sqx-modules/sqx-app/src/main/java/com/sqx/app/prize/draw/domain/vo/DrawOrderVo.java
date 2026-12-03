package com.sqx.app.prize.draw.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DrawOrderVo {
    private Long id;
    private String orderNo;
    private Integer drawType;
    private Long packId;
    private Long boxId;
    private Integer drawCount;
    private BigDecimal originalAmount;
    private BigDecimal plusCoinUsed;
    private BigDecimal plusCoinDeduct;
    private BigDecimal payAmount;
    private Boolean needPay;
    private Integer status;
    private LocalDateTime payTime;
    private List<DrawResultVo> results;
}
