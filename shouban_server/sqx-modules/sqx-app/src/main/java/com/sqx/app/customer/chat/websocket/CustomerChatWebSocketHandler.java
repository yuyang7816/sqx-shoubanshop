package com.sqx.app.customer.chat.websocket;

import com.sqx.app.customer.chat.service.CustomerChatService;
import com.sqx.app.customer.chat.support.CustomerChatPushUtil;
import com.sqx.app.customer.chat.support.CustomerChatSessionHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import javax.annotation.Resource;

@Slf4j
@Component
public class CustomerChatWebSocketHandler extends TextWebSocketHandler {

    @Resource
    private CustomerChatService customerChatService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String client = (String) session.getAttributes().get(CustomerChatSessionHolder.ATTR_CLIENT);
        Long userId = (Long) session.getAttributes().get(CustomerChatSessionHolder.ATTR_USER_ID);
        CustomerChatSessionHolder.addSession(client, userId, session);
        log.info("[customer-chat] connected client={} userId={}", client, userId);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        String payload = message.getPayload();
        if ("ping".equalsIgnoreCase(payload) || "\"ping\"".equals(payload)) {
            CustomerChatPushUtil.pushPong(session);
            return;
        }
        String client = (String) session.getAttributes().get(CustomerChatSessionHolder.ATTR_CLIENT);
        Long senderId = (Long) session.getAttributes().get(CustomerChatSessionHolder.ATTR_USER_ID);
        customerChatService.handleWebSocketPayload(client, senderId, payload);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String client = (String) session.getAttributes().get(CustomerChatSessionHolder.ATTR_CLIENT);
        Long userId = (Long) session.getAttributes().get(CustomerChatSessionHolder.ATTR_USER_ID);
        if (client != null && userId != null) {
            CustomerChatSessionHolder.removeSession(client, userId);
        }
        log.info("[customer-chat] closed client={} userId={}", client, userId);
    }
}
