package com.sqx.app.customer.chat.domain.bo;

import lombok.Data;

@Data
public class CustomerChatSendBo {
    /** 1=文本 2=商城订单 3=发货订单 4=售后订单 */
    private Integer msgType;
    /** 订单/发货/售后 ID（msgType>1 时必填） */
    private Long refId;
    /** 文本消息内容（msgType=1 或未传时必填） */
    private String content;
}
