package com.sqx.app.customer.chat.support;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public final class CustomerChatPushUtil {

    private CustomerChatPushUtil() {
    }

    public static void pushChat(Object payload, WebSocketSession session) {
        if (session == null || !session.isOpen()) {
            return;
        }
        sendJson(session, envelope("chat", payload));
    }

    public static void pushPong(WebSocketSession session) {
        if (session == null || !session.isOpen()) {
            return;
        }
        sendJson(session, envelope("pong", null));
    }

    public static void pushToAppUser(Long userId, Object payload) {
        pushChat(payload, CustomerChatSessionHolder.getSession(CustomerChatSessionHolder.CLIENT_APP, userId));
    }

    public static void pushToAllAdmins(Object payload) {
        CustomerChatSessionHolder.adminSessions().forEach(session -> pushChat(payload, session));
    }

    private static Map<String, Object> envelope(String type, Object data) {
        Map<String, Object> map = new HashMap<>(2);
        map.put("type", type);
        map.put("data", data);
        return map;
    }

    private static void sendJson(WebSocketSession session, Object payload) {
        try {
            session.sendMessage(new TextMessage(JSON.toJSONString(payload)));
        } catch (IOException e) {
            log.warn("[customer-chat] push failed sessionId={}", session.getId(), e);
        }
    }
}
