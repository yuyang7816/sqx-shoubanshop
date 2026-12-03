package com.sqx.app.mall.goods.domain.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class MallGoodsUpdateBo extends MallGoodsSaveBo {
    @NotNull(message = "商品ID不能为空")
    private Long id;
    private Integer status;
}
