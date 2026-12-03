package com.sqx.app.feedback.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class FeedbackAdminPageBo extends PageParam {

    @Schema(description = "用户手机号（精确匹配）")
    private String userPhone;

    @Schema(description = "联系方式（模糊筛选）")
    private String contact;

    @Schema(description = "处理状态：0待处理 1已处理")
    private Integer status;
}
