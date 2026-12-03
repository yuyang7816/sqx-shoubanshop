package com.sqx.app.base.user.support;

import org.apache.commons.lang3.StringUtils;

/**
 * 用户默认头像
 */
public final class UserAvatarSupport {

    public static final String DEFAULT_AVATAR = "/static/image/default-avatar.png";

    private UserAvatarSupport() {
    }

    public static String resolve(String avatar) {
        String value = StringUtils.trimToEmpty(avatar);
        if (StringUtils.isBlank(value) || "null".equalsIgnoreCase(value) || "undefined".equalsIgnoreCase(value)) {
            return DEFAULT_AVATAR;
        }
        return value;
    }

    /** 写入数据库时，默认头像路径视为未设置头像 */
    public static String normalizeForSave(String avatar) {
        String value = StringUtils.trimToEmpty(avatar);
        if (StringUtils.isBlank(value) || DEFAULT_AVATAR.equals(value)) {
            return "";
        }
        return value;
    }
}
