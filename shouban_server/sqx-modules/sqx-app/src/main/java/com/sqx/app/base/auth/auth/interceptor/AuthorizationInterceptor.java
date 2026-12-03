package com.sqx.app.base.auth.auth.interceptor;


import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.auth.auth.annotation.OptionalLogin;
import com.sqx.common.core.exception.SqxException;
import com.sqx.common.shiro.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 权限(Token)验证
 *
 */
@Component
public class AuthorizationInterceptor extends HandlerInterceptorAdapter {
    @Autowired
    private JwtUtil jwtUtil;

    public static final String USER_KEY = "userId";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Login loginAnnotation = null;
        OptionalLogin optionalLoginAnnotation = null;
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            loginAnnotation = handlerMethod.getMethodAnnotation(Login.class);
            optionalLoginAnnotation = handlerMethod.getMethodAnnotation(OptionalLogin.class);
        } else {
            return true;
        }

        if (loginAnnotation == null && optionalLoginAnnotation == null) {
            return true;
        }

        String token = request.getHeader(jwtUtil.getHeader());
        if (StringUtils.isBlank(token)) {
            token = request.getParameter(jwtUtil.getHeader());
        }

        if (StringUtils.isBlank(token)) {
            if (loginAnnotation != null) {
                throw new SqxException(jwtUtil.getHeader() + "不能为空", HttpStatus.UNAUTHORIZED.value());
            }
            return true;
        }

        Claims claims = jwtUtil.getClaimByToken(token);
        if (claims == null || jwtUtil.isTokenExpired(claims.getExpiration())) {
            if (loginAnnotation != null) {
                throw new SqxException(jwtUtil.getHeader() + "失效，请重新登录", HttpStatus.UNAUTHORIZED.value());
            }
            return true;
        }

        String subject = claims.getSubject();
        if (StringUtils.isBlank(subject)) {
            if (loginAnnotation != null) {
                throw new SqxException(jwtUtil.getHeader() + "失效，请重新登录", HttpStatus.UNAUTHORIZED.value());
            }
            return true;
        }
        try {
            request.setAttribute(USER_KEY, Long.valueOf(subject));
        } catch (NumberFormatException ex) {
            if (loginAnnotation != null) {
                throw new SqxException(jwtUtil.getHeader() + "失效，请重新登录", HttpStatus.UNAUTHORIZED.value());
            }
        }

        return true;
    }
}
