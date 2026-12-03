package com.sqx.app.account.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class CancelAccountCommitBO {

    @Schema(description = "标题")
    private String title;

    @Schema(description = "注销说明")
    private String content;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "用户ID")
    private Long userId;
}
