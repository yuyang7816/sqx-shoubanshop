package com.sqx.app.customer.chat.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerChatConversationPageBo extends PageParam {
    private String userPhone;
}
