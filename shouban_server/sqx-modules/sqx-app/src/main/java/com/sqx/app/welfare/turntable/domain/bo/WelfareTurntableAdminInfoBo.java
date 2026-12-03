package com.sqx.app.welfare.turntable.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class WelfareTurntableAdminInfoBo {
    @NotNull(message = "奖品ID不能为空")
    private Long id;
}
