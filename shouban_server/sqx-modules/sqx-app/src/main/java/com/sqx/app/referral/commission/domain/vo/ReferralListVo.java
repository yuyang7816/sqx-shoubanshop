package com.sqx.app.referral.commission.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author chengming
 * @since 2025/8/4
 */
@Data
public class ReferralListVo {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "用户头像")
    private String avatar;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "交易标题")
    private String title;

    @Schema(description = "交易描述")
    private String description;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
