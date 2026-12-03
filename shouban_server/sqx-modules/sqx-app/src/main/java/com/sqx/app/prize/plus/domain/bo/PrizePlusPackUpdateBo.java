package com.sqx.app.prize.plus.domain.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class PrizePlusPackUpdateBo extends PrizePlusPackSaveBo {
    @NotNull(message = "套系ID不能为空")
    private Long id;
}
