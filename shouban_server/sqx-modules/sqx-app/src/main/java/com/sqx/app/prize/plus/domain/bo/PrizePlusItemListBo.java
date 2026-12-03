package com.sqx.app.prize.plus.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PrizePlusItemListBo {
    @NotNull(message = "套系ID不能为空")
    private Long packId;
    /** 赏等筛选（如 A/B/C） */
    private String grade;
    /** 奖品名称模糊筛选 */
    private String name;
}
