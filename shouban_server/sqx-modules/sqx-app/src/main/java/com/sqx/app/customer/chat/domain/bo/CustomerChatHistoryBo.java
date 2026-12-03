package com.sqx.app.customer.chat.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerChatHistoryBo extends PageParam {
    private Long userId;
    /** 拉取该 ID 之后的消息（增量） */
    private Long afterId;
    /** 单次拉取条数（非分页 limit） */
    private Integer messageLimit;
}
