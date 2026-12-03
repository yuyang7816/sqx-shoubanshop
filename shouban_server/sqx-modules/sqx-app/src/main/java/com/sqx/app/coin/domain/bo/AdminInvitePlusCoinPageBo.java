package com.sqx.app.coin.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class AdminInvitePlusCoinPageBo extends PageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户手机号（精确匹配）")
    private String userPhone;

    @Schema(description = "邀请级别：1=一级 2=二级")
    private Integer level;
}
