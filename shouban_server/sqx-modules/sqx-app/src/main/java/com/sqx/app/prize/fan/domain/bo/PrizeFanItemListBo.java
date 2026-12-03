package com.sqx.app.prize.fan.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PrizeFanItemListBo {
    @NotNull(message = "箱ID不能为空")
    private Long boxId;
    /** 赏等筛选（如 A/B/C） */
    private String grade;
    /** 奖品名称模糊筛选 */
    private String name;
}
