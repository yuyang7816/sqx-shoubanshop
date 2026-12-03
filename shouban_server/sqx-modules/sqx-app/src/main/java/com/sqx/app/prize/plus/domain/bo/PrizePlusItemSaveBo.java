package com.sqx.app.prize.plus.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class PrizePlusItemSaveBo {
    @NotNull(message = "套系ID不能为空")
    private Long packId;
    @NotBlank(message = "赏等不能为空")
    private String grade;
    @NotBlank(message = "奖品名称不能为空")
    private String name;
    private String imageUrl;
    /** 中奖概率（%） */
    private BigDecimal probability;
    /** 赏品类型：1现货 2预售 */
    private Integer goodsType;
    /** 库存（可选，null 表示不限） */
    private Integer stock;
}
