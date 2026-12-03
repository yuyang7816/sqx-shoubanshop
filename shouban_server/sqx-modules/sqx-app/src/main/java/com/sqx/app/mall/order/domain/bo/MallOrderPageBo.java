package com.sqx.app.mall.order.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MallOrderPageBo extends PageParam {
    /** 单状态筛选 */
    private Integer status;
    /** true 时筛选售后中/已退款（status 5、6） */
    private Boolean afterSale;
}
