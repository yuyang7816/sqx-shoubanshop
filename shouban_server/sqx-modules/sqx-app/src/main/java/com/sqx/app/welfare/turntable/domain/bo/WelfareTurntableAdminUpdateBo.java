package com.sqx.app.welfare.turntable.domain.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class WelfareTurntableAdminUpdateBo extends WelfareTurntableAdminSaveBo {
    @NotNull(message = "奖品ID不能为空")
    private Long id;
}
