package com.sqx.app.coin.domain.bo;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class PlusCoinExchangeCouponBo {
    @NotNull(message = "券模板ID不能为空")
    private Long templateId;
}
