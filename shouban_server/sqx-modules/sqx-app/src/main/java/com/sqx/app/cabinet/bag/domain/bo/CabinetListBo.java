package com.sqx.app.cabinet.bag.domain.bo;

import lombok.Data;

/**
 * 赏袋列表查询：goodsType 1现货 2预售，不传则返回全部
 */
@Data
public class CabinetListBo {
    /** 1现货 2预售，空=全部 Tab */
    private Integer goodsType;
}
