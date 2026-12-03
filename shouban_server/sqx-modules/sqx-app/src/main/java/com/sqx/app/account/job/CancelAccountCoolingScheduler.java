package com.sqx.app.account.job;

import com.sqx.app.account.service.CancelAccountService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class CancelAccountCoolingScheduler {

    @Resource
    private CancelAccountService cancelAccountService;

    @Scheduled(cron = "0 0 * * * ?")
    public void processExpiredCoolingRequests() {
        try {
            cancelAccountService.processExpiredCoolingRequests();
        } catch (Exception e) {
            log.warn("账号注销冷静期任务执行异常", e);
        }
    }
}
