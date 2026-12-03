package com.sqx.app.cabinet.delivery.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class DeliveryApplyAdminPageBo extends PageParam {
    /** 申请单号（精确匹配） */
    private String applyNo;
    /** 用户手机号（精确匹配） */
    private String userPhone;
    /** 0待处理 1已发货 2已完成 */
    private Integer status;
}
