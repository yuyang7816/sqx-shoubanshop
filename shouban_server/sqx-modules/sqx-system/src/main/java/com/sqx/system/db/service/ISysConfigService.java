package com.sqx.system.db.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.system.db.entity.SysConfigEntity;

/**
 * 系统配置信息
 *
 */
public interface ISysConfigService extends IService<SysConfigEntity> {


    String getConfigValue(String configKey);

    /**
     * 按 key 查询配置项；DB/缓存中不存在时返回 null（值允许为空字符串）。
     */
    SysConfigEntity findConfig(String configKey);

    void loadSysConfig();
}
