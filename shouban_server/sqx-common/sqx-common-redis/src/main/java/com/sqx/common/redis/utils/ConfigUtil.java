package com.sqx.common.redis.utils;

import com.alibaba.fastjson2.JSONObject;
import com.sqx.common.core.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * @author chengming
 * @since 2025/5/14
 */
@Slf4j
public class ConfigUtil {
    public static String getConfigValue(String paramKey) {
        String value = getConfigValueOrDefault(paramKey);
        if (StringUtils.isBlank(value)) {
            log.error("配置不存在: {}", paramKey);
            throw new BizException("配置不存在");
        }
        return value;
    }

    public static String getConfigValueOrDefault(String paramKey) {
        try {
            String key = RedisKeys.SYS_CONFIG_KEY + paramKey;
            if (!RedisUtil.hasKey(key)) {
                return null;
            }

            String config = RedisUtil.getCacheObject(key);
            if (StringUtils.isBlank(config)) {
                return null;
            }
            JSONObject configJson = JSONObject.parseObject(config);
            if (configJson == null) {
                return null;
            }
            return configJson.getString("paramValue");
        } catch (Exception e) {
            log.warn("读取配置失败，使用默认值: {}", paramKey, e);
            return null;
        }
    }
}
