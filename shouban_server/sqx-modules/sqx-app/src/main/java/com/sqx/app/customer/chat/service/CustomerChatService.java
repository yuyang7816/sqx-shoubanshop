package com.sqx.app.customer.chat.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.customer.chat.domain.bo.CustomerChatAdminSendBo;
import com.sqx.app.customer.chat.domain.bo.CustomerChatConversationPageBo;
import com.sqx.app.customer.chat.domain.bo.CustomerChatHistoryBo;
import com.sqx.app.customer.chat.domain.bo.CustomerChatSendBo;
import com.sqx.app.customer.chat.domain.vo.CustomerChatConversationVo;
import com.sqx.app.customer.chat.domain.vo.CustomerChatMessageVo;
import com.sqx.app.customer.chat.domain.vo.CustomerChatSummaryVo;

import java.util.List;

public interface CustomerChatService {

    CustomerChatMessageVo sendFromUser(Long userId, CustomerChatSendBo bo);

    CustomerChatMessageVo sendFromAdmin(Long adminId, CustomerChatAdminSendBo bo);

    List<CustomerChatMessageVo> userHistory(Long userId, CustomerChatHistoryBo bo);

    CustomerChatSummaryVo userSummary(Long userId);

    void markReadByUser(Long userId);

    List<CustomerChatMessageVo> adminHistory(CustomerChatHistoryBo bo);

    IPage<CustomerChatConversationVo> adminConversations(CustomerChatConversationPageBo bo);

    void markReadByAdmin(Long userId);

    void handleWebSocketPayload(String client, Long senderId, String payload);
}
