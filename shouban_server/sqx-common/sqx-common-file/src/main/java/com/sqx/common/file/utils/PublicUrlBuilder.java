package com.sqx.common.file.utils;

import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.SpringContextHolder;
import com.sqx.common.file.enums.FileError;
import com.sqx.common.redis.utils.ConfigUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.env.Environment;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;

/**
 * 构建本地上传文件的公网 HTTPS 访问地址（禁止返回 localhost / 内网 IP）。
 */
public final class PublicUrlBuilder {

    private static final String CONFIG_FILE_PUBLIC_BASE_URL = "file_public_base_url";
    private static final String SPRING_FILE_PUBLIC_BASE_URL = "sqx.file.public-base-url";

    private PublicUrlBuilder() {
    }

    public static String buildUploadUrl(String filePath) {
        String base = resolvePublicBaseUrl();
        return base + normalizeFilePath(filePath);
    }

    private static String resolvePublicBaseUrl() {
        String configured = firstNonBlank(
                ConfigUtil.getConfigValue(CONFIG_FILE_PUBLIC_BASE_URL),
                System.getenv("FILE_PUBLIC_BASE_URL"),
                getSpringProperty(SPRING_FILE_PUBLIC_BASE_URL)
        );
        if (StringUtils.isBlank(configured)) {
            throw new BizException(FileError.PUBLIC_URL_NOT_CONFIGURED);
        }

        configured = normalizeBaseUrl(configured);
        if (isLocalOrPrivateBase(configured)) {
            throw new BizException(FileError.PUBLIC_URL_NOT_CONFIGURED);
        }
        return appendContextPathIfNeeded(configured);
    }

    static String normalizeBaseUrl(String base) {
        String value = base.trim().replaceAll("/+$", "");
        if (value.startsWith("http://")) {
            value = "https://" + value.substring(7);
        } else if (!value.startsWith("https://")) {
            value = "https://" + value;
        }
        return value;
    }

    public static String normalizeFilePath(String filePath) {
        if (StringUtils.isBlank(filePath)) {
            return "";
        }
        String path = filePath.trim().replace('\\', '/');
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        return path;
    }

    static boolean isLocalOrPrivateBase(String base) {
        try {
            URI uri = URI.create(base);
            String host = uri.getHost();
            if (StringUtils.isBlank(host)) {
                return true;
            }
            if ("localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host) || "0.0.0.0".equals(host)) {
                return true;
            }
            InetAddress address = InetAddress.getByName(host);
            return address.isAnyLocalAddress()
                    || address.isLoopbackAddress()
                    || address.isLinkLocalAddress()
                    || address.isSiteLocalAddress();
        } catch (IllegalArgumentException | UnknownHostException ex) {
            return true;
        }
    }

    private static String appendContextPathIfNeeded(String base) {
        String contextPath = getContextPath();
        if (StringUtils.isBlank(contextPath) || "/".equals(contextPath)) {
            return base;
        }
        if (base.endsWith(contextPath)) {
            return base;
        }
        return base + contextPath;
    }

    private static String getContextPath() {
        Environment environment = SpringContextHolder.getBean(Environment.class);
        String contextPath = environment.getProperty("server.servlet.context-path");
        return contextPath == null ? "" : contextPath;
    }

    private static String getSpringProperty(String key) {
        Environment environment = SpringContextHolder.getBean(Environment.class);
        return environment.getProperty(key);
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (StringUtils.isNotBlank(value)) {
                return value.trim();
            }
        }
        return null;
    }
}
