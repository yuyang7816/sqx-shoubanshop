package com.sqx.app.coin.domain.bo;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

@Data
public class PlusCoinExchangeTurntableBo {
    @Min(value = 1, message = "至少兑换1次")
    @Max(value = 10, message = "单次最多兑换10次")
    private Integer count = 1;
}
