package com.sqx.app.prize.fan.domain.bo;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class PrizeFanItemSaveBo {
    @NotNull(message = "箱ID不能为空")
    private Long boxId;
    /** 赏等（如 A/B/C） */
    private String grade;
    @NotBlank(message = "奖品名称不能为空")
    private String name;
    private String imageUrl;
    /** 该赏等总数量 */
    @NotNull(message = "总数量不能为空")
    @Min(value = 0, message = "总数量不能为负")
    private Integer totalQty;
    /** 剩余数量（默认等于总数量） */
    @Min(value = 0, message = "剩余数量不能为负")
    private Integer remainQty;
    /** 是否赠品：0否 1是 */
    private Integer isGift;
}
