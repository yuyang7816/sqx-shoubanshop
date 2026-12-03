package com.sqx.app.customer.chat.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.app.customer.chat.domain.entity.CustomerChatMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerChatMessageMapper extends BaseMapper<CustomerChatMessage> {
}
