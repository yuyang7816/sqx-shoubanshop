package com.sqx.app.customer.chat.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class CustomerChatAdminSendBo {
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    @NotBlank(message = "消息内容不能为空")
    private String content;
}
