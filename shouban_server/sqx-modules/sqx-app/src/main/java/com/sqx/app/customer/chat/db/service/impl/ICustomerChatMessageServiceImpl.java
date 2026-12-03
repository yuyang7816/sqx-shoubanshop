package com.sqx.app.customer.chat.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.customer.chat.db.mapper.CustomerChatMessageMapper;
import com.sqx.app.customer.chat.db.service.ICustomerChatMessageService;
import com.sqx.app.customer.chat.domain.entity.CustomerChatMessage;
import org.springframework.stereotype.Service;

@Service
public class ICustomerChatMessageServiceImpl extends ServiceImpl<CustomerChatMessageMapper, CustomerChatMessage>
        implements ICustomerChatMessageService {
}
