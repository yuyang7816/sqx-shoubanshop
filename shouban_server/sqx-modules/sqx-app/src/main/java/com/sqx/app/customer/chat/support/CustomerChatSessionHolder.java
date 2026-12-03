package com.sqx.app.customer.chat.support;

import org.springframework.web.socket.WebSocketSession;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 在线客服 WebSocket 会话（按 client 角色隔离，避免管理端与 C 端 userId 冲突）
 */
public final class CustomerChatSessionHolder {

    public static final String ATTR_CLIENT = "customerChatClient";
    public static final String ATTR_USER_ID = "customerChatUserId";
    public static final String CLIENT_APP = "app";
    public static final String CLIENT_ADMIN = "admin";

    private static final Map<String, WebSocketSession> SESSION_MAP = new ConcurrentHashMap<>();

    private CustomerChatSessionHolder() {
    }

    public static String sessionKey(String client, Long userId) {
        return client + ":" + userId;
    }

    public static void addSession(String client, Long userId, WebSocketSession session) {
        SESSION_MAP.put(sessionKey(client, userId), session);
    }

    public static void removeSession(String client, Long userId) {
        SESSION_MAP.remove(sessionKey(client, userId));
    }

    public static WebSocketSession getSession(String client, Long userId) {
        return SESSION_MAP.get(sessionKey(client, userId));
    }

    public static Collection<WebSocketSession> adminSessions() {
        return SESSION_MAP.entrySet().stream()
                .filter(entry -> entry.getKey().startsWith(CLIENT_ADMIN + ":"))
                .map(Map.Entry::getValue)
                .collect(Collectors.toList());
    }
}
