package com.sqx.app.customer.chat.websocket;

import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.customer.chat.support.CustomerChatSessionHolder;
import com.sqx.common.core.exception.SqxException;
import com.sqx.common.shiro.utils.JwtUtil;
import com.sqx.system.db.service.ISysUserService;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Slf4j
@Component
public class CustomerChatHandshakeInterceptor implements HandshakeInterceptor {

    @Resource
    private JwtUtil jwtUtil;
    @Resource
    private IUserService iUserService;
    @Autowired
    private ISysUserService iSysUserService;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        HttpServletRequest httpRequest = ((org.springframework.http.server.ServletServerHttpRequest) request).getServletRequest();
        String token = httpRequest.getHeader(jwtUtil.getHeader());
        if (StringUtils.isBlank(token)) {
            token = httpRequest.getParameter(jwtUtil.getHeader());
        }
        if (StringUtils.isBlank(token)) {
            throw new SqxException(jwtUtil.getHeader() + "不能为空", HttpStatus.UNAUTHORIZED.value());
        }
        Claims claims = jwtUtil.getClaimByToken(token);
        if (claims == null || jwtUtil.isTokenExpired(claims.getExpiration())) {
            throw new SqxException(jwtUtil.getHeader() + "失效，请重新登录", HttpStatus.UNAUTHORIZED.value());
        }
        Long userId = Long.valueOf(claims.getSubject());
        String client = StringUtils.defaultIfBlank(httpRequest.getParameter("client"), CustomerChatSessionHolder.CLIENT_APP);
        if (!CustomerChatSessionHolder.CLIENT_APP.equals(client) && !CustomerChatSessionHolder.CLIENT_ADMIN.equals(client)) {
            throw new SqxException("client 参数无效", HttpStatus.BAD_REQUEST.value());
        }
        if (CustomerChatSessionHolder.CLIENT_APP.equals(client)) {
            if (iUserService.getById(userId) == null) {
                throw new SqxException("用户不存在", HttpStatus.UNAUTHORIZED.value());
            }
        } else if (iSysUserService.getById(userId) == null) {
            throw new SqxException("管理员不存在", HttpStatus.UNAUTHORIZED.value());
        }
        attributes.put(CustomerChatSessionHolder.ATTR_CLIENT, client);
        attributes.put(CustomerChatSessionHolder.ATTR_USER_ID, userId);
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        if (exception != null) {
            log.warn("[customer-chat] handshake failed", exception);
        }
    }
}
