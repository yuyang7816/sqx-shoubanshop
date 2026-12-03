package com.sqx.app.customer.chat.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import javax.annotation.Resource;

@Slf4j
@Configuration
@EnableWebSocket
public class CustomerChatWebSocketConfig {

    public static final String WS_PATH = "/ws/customer-chat";

    @Resource
    private CustomerChatWebSocketHandler customerChatWebSocketHandler;
    @Resource
    private CustomerChatHandshakeInterceptor customerChatHandshakeInterceptor;

    @Bean
    public WebSocketConfigurer customerChatWebSocketConfigurer() {
        log.info("[customer-chat] register websocket path: {}", WS_PATH);
        return registry -> registry
                .addHandler(customerChatWebSocketHandler, WS_PATH)
                .addInterceptors(customerChatHandshakeInterceptor)
                .setAllowedOrigins("*");
    }
}
