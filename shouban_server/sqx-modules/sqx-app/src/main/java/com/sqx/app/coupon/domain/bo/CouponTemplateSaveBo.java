package com.sqx.app.coupon.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponTemplateSaveBo {
    @NotBlank(message = "券名称不能为空")
    private String name;
    @NotNull(message = "抵扣金额不能为空")
    private BigDecimal amount;
    /** 使用门槛，默认 0 表示无门槛 */
    private BigDecimal threshold;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    /** 发放总量，0 表示不限 */
    private Integer totalCount;
    /** 0免费领取 1PLUS币兑换 */
    private Integer receiveType;
    /** PLUS币兑换所需数量 */
    private Integer coinCost;
    /** 每人每日兑换上限，0不限 */
    private Integer dailyExchangeLimit;
}
