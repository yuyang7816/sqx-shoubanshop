package com.sqx.app.base.user.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "管理端用户画像")
public class AdminUserProfileVo extends UserVo {

    @Schema(description = "商城订单数")
    private Long mallOrderCount;

    @Schema(description = "抽奖订单数")
    private Long prizeDrawCount;

    @Schema(description = "赏袋物品数")
    private Long cabinetBagCount;

    @Schema(description = "待审核售后数")
    private Long pendingRefundCount;

    @Schema(description = "最近商城订单（最多 5 条）")
    private List<RecentMallOrder> recentMallOrders;

    @Schema(description = "最近售后申请（最多 3 条）")
    private List<RecentRefund> recentRefunds;

    @Data
    @Schema(description = "最近商城订单摘要")
    public static class RecentMallOrder {

        @Schema(description = "订单号")
        private String orderNo;

        @Schema(description = "商品名称")
        private String goodsName;

        @Schema(description = "订单状态")
        private Integer status;

        @Schema(description = "下单时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createTime;
    }

    @Data
    @Schema(description = "最近售后申请摘要")
    public static class RecentRefund {

        @Schema(description = "售后单号")
        private String refundNo;

        @Schema(description = "商品名称")
        private String goodsName;

        @Schema(description = "售后状态")
        private Integer status;

        @Schema(description = "申请时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createTime;
    }
}
