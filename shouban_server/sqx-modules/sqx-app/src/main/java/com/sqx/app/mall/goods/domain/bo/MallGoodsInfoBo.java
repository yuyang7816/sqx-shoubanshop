package com.sqx.app.mall.goods.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class MallGoodsInfoBo {
    @NotNull(message = "商品ID不能为空")
    private Long id;
}
