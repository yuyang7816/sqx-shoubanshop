package com.sqx.app.account.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class CancelAccountAdminPageBo extends PageParam {

    @Schema(description = "用户手机号（精确匹配）")
    private String userPhone;

    @Schema(description = "处理状态：0待处理 1已通过 2已驳回")
    private Integer status;
}
