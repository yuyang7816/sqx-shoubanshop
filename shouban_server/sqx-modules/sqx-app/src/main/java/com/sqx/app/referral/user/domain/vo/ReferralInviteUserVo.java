package com.sqx.app.referral.user.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReferralInviteUserVo {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "昵称")
    private String userName;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邀请层级：1一级 2二级")
    private Integer level;

    @Schema(description = "一级好友昵称（二级好友时展示）")
    private String parentNickName;

    @Schema(description = "注册时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
