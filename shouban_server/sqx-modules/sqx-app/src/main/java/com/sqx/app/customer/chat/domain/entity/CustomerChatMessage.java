package com.sqx.app.customer.chat.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_customer_chat_message")
public class CustomerChatMessage implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /** C端用户 ID（会话归属） */
    private Long userId;
    /** 1=用户 2=客服 */
    private Integer senderType;
    private Long senderId;
    private String content;
    /** 1=文本 2=商城订单 3=发货订单 4=售后订单 */
    private Integer msgType;
    /** 订单卡片快照 JSON */
    private String extraData;
    /** 0=未读 1=已读 */
    private Integer readStatus;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
