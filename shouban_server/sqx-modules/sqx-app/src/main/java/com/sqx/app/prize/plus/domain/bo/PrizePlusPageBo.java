package com.sqx.app.prize.plus.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class PrizePlusPageBo extends PageParam {
    /** 套系名称（管理端模糊筛选） */
    private String name;
    /** 上下架状态：0下架 1上架（管理端筛选） */
    private Integer status;
}
