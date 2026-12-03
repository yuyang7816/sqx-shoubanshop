package com.sqx.app.base.user.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class UpdateSendMsgBO {

    @NotNull(message = "消息通知开关不能为空")
    @Schema(description = "1开启 2关闭")
    private Integer isSendMsg;
}
