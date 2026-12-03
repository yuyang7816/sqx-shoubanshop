package com.sqx.app.customer.chat.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CustomerChatConversationVo {
    private Long userId;
    private String userName;
    private String userPhone;
    private String userAvatar;
    private String lastContent;
    private LocalDateTime lastTime;
    private Long unreadCount;
}
