package com.sqx.app.cabinet.delivery.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DeliveryApplyVo {
    private Long id;
    private Long userId;
    /** 用户昵称（管理端展示） */
    private String userName;
    /** 用户手机号（管理端展示） */
    private String userPhone;
    private String applyNo;
    private String itemIds;
    private Integer itemCount;
    private BigDecimal freightAmount;
    /** 运费抵扣消耗PLUS币 */
    private BigDecimal plusCoinUsed;
    /** PLUS币抵扣运费金额 */
    private BigDecimal plusCoinDeduct;
    /** 现金应付运费 */
    private BigDecimal cashPayAmount;
    /** 最多可用PLUS币（预览） */
    private Integer maxPlusCoinUsable;
    /** 最多可抵扣金额（预览） */
    private BigDecimal maxPlusCoinDeduct;
    private String addressSnapshot;
    /** 0待处理 1已发货 2已完成 */
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime shipTime;
    /** 物流公司 */
    private String expressCompany;
    /** 物流单号 */
    private String expressNo;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    /** 是否需要支付运费 */
    private Boolean needPayFreight;
    /** 是否可发货（运费已付或包邮且赏品已锁定） */
    private Boolean readyToShip;
    /** 收货地址文本（格式化） */
    private String addressText;
    /** 状态中文 */
    private String statusText;
    /** 是否可查看物流轨迹 */
    private Boolean canViewLogistics;
    /** 是否可取消（未发货） */
    private Boolean canCancel;
    /** 关联赏品明细（管理端详情） */
    private List<DeliveryApplyItemVo> items;
    /** 列表封面图（第一件赏品） */
    private String coverImageUrl;
    /** 赏品名称摘要 */
    private String itemNamesText;
}
