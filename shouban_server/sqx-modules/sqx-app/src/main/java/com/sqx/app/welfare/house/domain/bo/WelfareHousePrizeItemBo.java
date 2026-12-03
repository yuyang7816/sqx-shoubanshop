package com.sqx.app.welfare.house.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class WelfareHousePrizeItemBo {
    @NotBlank(message = "奖品名称不能为空")
    private String prizeName;
    private String prizeImage;
}
