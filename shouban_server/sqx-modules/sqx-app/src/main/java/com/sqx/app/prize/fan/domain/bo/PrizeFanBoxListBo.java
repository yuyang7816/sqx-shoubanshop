package com.sqx.app.prize.fan.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PrizeFanBoxListBo {
    @NotNull(message = "套系ID不能为空")
    private Long packId;
    /** 箱序号筛选（管理端） */
    private Integer boxNo;
    /** 箱状态：0进行中 1已抽完（管理端筛选） */
    private Integer status;
}
