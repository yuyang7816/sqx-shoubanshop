package com.sqx.app.coin.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sqx.app.base.user.support.AdminUserQuerySupport;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdminInvitePlusCoinVo implements AdminUserQuerySupport.UserBrief {

    private Long id;

    private Long userId;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "PLUS 币数量")
    private BigDecimal amount;

    @Schema(description = "业务类型")
    private Integer bizType;

    @Schema(description = "邀请级别：1=一级 2=二级")
    private Integer level;

    @Schema(description = "关联订单ID（订单分佣时有值）")
    private Long orderId;

    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
