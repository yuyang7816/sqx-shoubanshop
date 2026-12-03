package com.sqx.app.welfare.cdk.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class WelfareCdkAdminPageBo extends PageParam {
    /** 兑换码（精确筛选） */
    private String code;
    /** 状态：0停用 1启用 */
    private Integer status;
}
