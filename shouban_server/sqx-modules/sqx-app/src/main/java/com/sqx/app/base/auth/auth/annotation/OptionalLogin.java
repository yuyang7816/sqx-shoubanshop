package com.sqx.app.base.auth.auth.annotation;

import java.lang.annotation.*;

/**
 * 可选登录校验：有 token 则解析 userId，无 token 或无效 token 不拦截。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OptionalLogin {
}
