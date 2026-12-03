package com.sqx.app.base.messages.support;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

/**
 * 站内信与在线 IM 客服隔离：系统消息列表/未读数不包含客服会话通知。
 */
public final class MessageImChatExclusion {

    private static final String IM_CHAT_URL_PATTERN = "%imChat%";
    private static final String CUSTOMER_CHAT_URL_PATTERN = "%customer-chat%";

    private MessageImChatExclusion() {
    }

    public static void apply(QueryWrapper<?> wrapper) {
        wrapper.and(w -> w.isNull("url").or(w2 -> w2
                .apply("url not like {0}", IM_CHAT_URL_PATTERN)
                .apply("url not like {0}", CUSTOMER_CHAT_URL_PATTERN)));
        wrapper.and(w -> w.isNull("title")
                .or().notIn("title", "客服回复", "在线客服", "客服消息"));
    }

    public static boolean isImChatMessage(String url, String title) {
        String urlText = url == null ? "" : url.trim();
        if (urlText.contains("imChat") || urlText.contains("customer-chat") || urlText.contains("customerChat")) {
            return true;
        }
        if (title == null) {
            return false;
        }
        String titleText = title.trim();
        return "客服回复".equals(titleText)
                || "在线客服".equals(titleText)
                || "客服消息".equals(titleText);
    }
}
