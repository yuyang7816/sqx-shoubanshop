package com.sqx.app.base.messages.support;

import com.sqx.app.base.messages.db.service.IMessagesService;
import com.sqx.app.base.messages.domain.entity.Messages;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 用户站内消息通知（写入 messages 表，App 消息中心展示）。
 */
@Slf4j
@Component
public class AppInboxNotifier {

    private static final int TYPE_USER = 2;

    @Resource
    private IMessagesService iMessagesService;

    public void notifyUser(Long userId, String title, String content, String url, Long dataId) {
        if (userId == null || StringUtils.isBlank(title)) {
            return;
        }
        try {
            Messages message = new Messages();
            message.setUserId(userId);
            message.setTitle(title.trim());
            message.setContent(StringUtils.defaultString(content));
            message.setType(TYPE_USER);
            message.setUrl(StringUtils.trimToNull(url));
            message.setDataId(dataId);
            message.setIsRead(0);
            iMessagesService.save(message);
        } catch (Exception ex) {
            log.warn("站内消息发送失败: userId={}, title={}, reason={}", userId, title, ex.getMessage());
        }
    }
}
