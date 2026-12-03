package com.sqx.app.coupon.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponTemplateVo {
    /** 券模板ID */
    private Long id;
    /** 券名称 */
    private String name;
    /** 抵扣金额 */
    private BigDecimal amount;
    /** 使用门槛（满多少可用） */
    private BigDecimal threshold;
    /** 可领取开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    /** 可领取/使用截止时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    /** 发放总量（0 表示不限） */
    private Integer totalCount;
    /** 已领取数量 */
    private Integer receivedCount;
    /** 状态：0停用 1启用 */
    private Integer status;
    /** 0免费领取 1PLUS币兑换 */
    private Integer receiveType;
    /** PLUS币兑换所需数量 */
    private Integer coinCost;
    /** 每人每日兑换上限，0不限 */
    private Integer dailyExchangeLimit;
    /** 今日剩余可兑换次数（兑换券） */
    private Integer todayRemain;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
