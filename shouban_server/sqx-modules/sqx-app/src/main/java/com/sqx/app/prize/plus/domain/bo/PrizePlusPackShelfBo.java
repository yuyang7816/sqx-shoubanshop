package com.sqx.app.prize.plus.domain.bo;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class PrizePlusPackShelfBo {
    @NotNull(message = "套系ID不能为空")
    private Long id;
    /** 上下架状态：0下架 1上架 */
    @NotNull(message = "上下架状态不能为空")
    @Min(value = 0, message = "上下架状态只能为0或1")
    @Max(value = 1, message = "上下架状态只能为0或1")
    private Integer status;
}
