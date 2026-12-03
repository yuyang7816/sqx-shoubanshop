package com.sqx.app.customer.chat.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CustomerChatMessageVo {
    private Long id;
    private Long userId;
    /** 1=用户 2=客服 */
    private Integer senderType;
    private Long senderId;
    private String content;
    /** 1=文本 2=商城订单 3=发货订单 4=售后订单 */
    private Integer msgType;
    /** 订单卡片 JSON */
    private String extraData;
    private Integer readStatus;
    private LocalDateTime createTime;
    private String userName;
    private String userPhone;
    private String userAvatar;
}
