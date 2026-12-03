package com.sqx.app.mall.order.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MallOrderVo {
    private Long id;
    private String orderNo;
    private Long userId;
    /** 下单用户昵称（管理端展示） */
    private String userName;
    /** 下单用户手机号（管理端展示） */
    private String userPhone;
    private Long goodsId;
    private String goodsName;
    private String goodsImage;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal goodsAmount;
    private BigDecimal freightAmount;
    private BigDecimal plusCoinUsed;
    private BigDecimal plusCoinDeduct;
    private BigDecimal couponAmount;
    private BigDecimal payAmount;
    /** 创建后是否还需在线/余额支付 */
    private Boolean needPay;
    private Long couponId;
    /** 1快递 2入赏袋 */
    private Integer deliveryType;
    private String addressSnapshot;
    private String remark;
    /** 0待支付 1待发货 2已发货 3已完成 4已取消 5售后中 6已退款 */
    private Integer status;
    private String payType;
    /** 第三方支付流水号 */
    private String transactionId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 最近一条售后记录 ID（用户端订单详情） */
    private Long refundId;
    /** 售后状态：0待审核 1已同意 2已拒绝 3已退款 */
    private Integer refundStatus;
    private String refundStatusText;
    /** 用户申请售后原因 */
    private String refundReason;
    /** 商家审核备注（拒绝原因等） */
    private String refundAuditRemark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime refundAuditTime;
}
