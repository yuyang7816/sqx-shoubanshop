package com.sqx.app.base.appConfig.service.impl;

import com.sqx.app.base.appConfig.domain.bo.SysConfigInfoBO;
import com.sqx.app.base.appConfig.domain.vo.NewbieGuideVo;
import com.sqx.app.base.appConfig.domain.vo.SysConfigVO;
import com.sqx.app.base.appConfig.service.AppConfigService;
import com.sqx.app.base.enums.AppError;
import com.sqx.common.core.exception.BizException;
import com.sqx.system.db.entity.SysConfigEntity;
import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author chengming
 * @since 2025/6/9
 */
@Service
public class AppConfigServiceImpl implements AppConfigService {

    private static final String KEY_NEWBIE_GUIDE_CONTENT = "sys_newbie_guide_content";

    @Resource
    private ISysConfigService sysConfigService;

    @Override
    public SysConfigVO info(SysConfigInfoBO sysConfigInfoBO) {
        SysConfigEntity config = sysConfigService.findConfig(sysConfigInfoBO.getKey());
        if (config == null) {
            throw new BizException(AppError.CONFIG_NOT_FOUND);
        }

        SysConfigVO vo = new SysConfigVO();
        vo.setValue(StringUtils.trimToEmpty(config.getParamValue()));
        return vo;
    }

    @Override
    public NewbieGuideVo newbieGuide() {
        NewbieGuideVo vo = new NewbieGuideVo();
        vo.setContent(readConfigValue(KEY_NEWBIE_GUIDE_CONTENT));
        return vo;
    }

    private String readConfigValue(String key) {
        SysConfigEntity config = sysConfigService.findConfig(key);
        if (config == null) {
            return "";
        }
        return StringUtils.trimToEmpty(config.getParamValue());
    }
}
