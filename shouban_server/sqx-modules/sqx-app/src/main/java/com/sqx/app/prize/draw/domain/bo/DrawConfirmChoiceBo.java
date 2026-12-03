package com.sqx.app.prize.draw.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class DrawConfirmChoiceBo {
    @NotNull(message = "抽奖结果ID不能为空")
    private Long resultId;
    /** 1购买领取 2不购买入魔王柜 */
    @NotNull(message = "请选择处理方式")
    private Integer choice;
}
