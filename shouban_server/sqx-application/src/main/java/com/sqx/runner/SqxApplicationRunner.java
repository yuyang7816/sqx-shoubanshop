package com.sqx.runner;

import com.sqx.common.core.exception.BizException;
import com.sqx.common.pay.channel.wechat.manager.WxPayServiceManager;
import com.sqx.system.db.service.ISysConfigService;
import com.sqx.system.service.SysMenuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author chengming
 * @since 2024/7/23
 */
@Slf4j
@Component
public class SqxApplicationRunner implements ApplicationRunner {
    @Resource
    private ISysConfigService sysConfigService;
    @Resource
    private SysMenuService sysMenuService;
    @Resource
    private WxPayServiceManager wxPayServiceManager;

    /** 本地联调 mock 支付：允许跳过微信支付客户端初始化失败 */
    @Value("${sqx.pay.mock-enabled:false}")
    private boolean payMockEnabled;

    @Override
    public void run(ApplicationArguments args) {
        log.info("初始化系统配置...");
        sysConfigService.loadSysConfig();

        log.info("缓存系统菜单");
        sysMenuService.loadSysMenu();

        log.info("加载微信客户端");
        try {
            wxPayServiceManager.initializeWxPayServices();
        } catch (BizException ex) {
            if (payMockEnabled) {
                log.warn("sqx.pay.mock-enabled=true，跳过微信支付客户端初始化: {}", ex.getMessage());
            } else {
                throw ex;
            }
        }
    }
}
