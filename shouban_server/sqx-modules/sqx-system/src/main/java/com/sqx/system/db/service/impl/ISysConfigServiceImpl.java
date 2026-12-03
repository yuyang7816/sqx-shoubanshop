package com.sqx.system.db.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.core.exception.SqxException;
import com.sqx.common.redis.utils.RedisKeys;
import com.sqx.common.redis.utils.RedisUtil;
import com.sqx.system.db.entity.SysConfigEntity;
import com.sqx.system.db.mapper.SysConfigDao;
import com.sqx.system.db.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Phase 0 联调：启动必需配置键（缺失时从 DB 补写缓存） */
@Slf4j
@Service
public class ISysConfigServiceImpl extends ServiceImpl<SysConfigDao, SysConfigEntity> implements ISysConfigService {

    private static final List<String> STARTUP_CONFIG_KEYS = Arrays.asList(
            "sys_server_name",
            "sms_provider",
            "sys_user_ma_appid",
            "sys_user_ma_secret",
            "pay_wechat_mch_id",
            "pay_wechat_mch_key",
            "sys_wx_key_path",
            "sys_wechat_app_appid",
            "sys_wechat_h5_appid",
            "sys_wechat_jsapi_appid",
            "sys_wechat_jsapi_secret",
            "file_public_base_url",
            "pay_ali_appid",
            "pay_ali_public_key",
            "pay_ali_private_key",
            "pay_ali_mode",
            "pay_ali_sandbox",
            "sys_withdraw_max",
            "sys_withdraw_min",
            "sys_withdraw_rate"
    );

    @Override
    public SysConfigEntity findConfig(String configKey) {
        if (StringUtils.isBlank(configKey)) {
            return null;
        }
        String cacheKey = RedisKeys.SYS_CONFIG_KEY + configKey;
        if (RedisUtil.hasKey(cacheKey)) {
            String cacheSysConfig = RedisUtil.getCacheObject(cacheKey);
            return JSONObject.parseObject(cacheSysConfig, SysConfigEntity.class);
        }
        SysConfigEntity sysConfig = this.getOne(new LambdaQueryWrapper<SysConfigEntity>()
                .eq(SysConfigEntity::getParamKey, configKey));
        if (sysConfig != null) {
            RedisUtil.setCacheObject(cacheKey, JSONObject.toJSONString(sysConfig));
        }
        return sysConfig;
    }

    @Override
    public String getConfigValue(String configKey) {
        SysConfigEntity sysConfig = findConfig(configKey);
        if (Objects.isNull(sysConfig)) {
            throw new SqxException("系统配置不存在");
        }
        return StringUtils.trimToEmpty(sysConfig.getParamValue());
    }

    @Override
    public void loadSysConfig() {
        List<SysConfigEntity> sysConfigList = this.list();
        int cached = 0;
        if (CollectionUtils.isNotEmpty(sysConfigList)) {
            // 顺序写入，避免 parallelStream 与 RedisKeyPrefix 可见性导致 key 前缀不一致
            for (SysConfigEntity item : sysConfigList) {
                if (item == null || StringUtils.isBlank(item.getParamKey())) {
                    continue;
                }
                RedisUtil.setCacheObject(
                        RedisKeys.SYS_CONFIG_KEY + item.getParamKey(),
                        JSONObject.toJSONString(item));
                cached++;
            }
        }
        ensureStartupConfigsCached();
        log.info("系统配置已加载到缓存: db={} cached={}", sysConfigList == null ? 0 : sysConfigList.size(), cached);
    }

    /**
     * 启动必需配置：批量缓存后逐键校验，缺失则从 DB 补写（本地联调 pay 占位配置）。
     */
    private void ensureStartupConfigsCached() {
        for (String paramKey : STARTUP_CONFIG_KEYS) {
            String cacheKey = RedisKeys.SYS_CONFIG_KEY + paramKey;
            if (RedisUtil.hasKey(cacheKey)) {
                continue;
            }
            SysConfigEntity config = this.getOne(new LambdaQueryWrapper<SysConfigEntity>()
                    .eq(SysConfigEntity::getParamKey, paramKey));
            if (config == null) {
                log.warn("启动配置缺失（DB 与缓存均无）: {}，请执行 sql/03_init_config.sql", paramKey);
                continue;
            }
            RedisUtil.setCacheObject(cacheKey, JSONObject.toJSONString(config));
            log.info("已从 DB 补写启动配置到缓存: {}", paramKey);
        }
    }
}
