package com.sqx.app.base.user.domain.vo;

import com.sqx.app.base.user.domain.entity.UserEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class AdminUserListVo extends UserEntity {

    @Schema(description = "一级邀请累计 PLUS 币")
    private BigDecimal level1PlusCoin;

    @Schema(description = "二级邀请累计 PLUS 币")
    private BigDecimal level2PlusCoin;
}
