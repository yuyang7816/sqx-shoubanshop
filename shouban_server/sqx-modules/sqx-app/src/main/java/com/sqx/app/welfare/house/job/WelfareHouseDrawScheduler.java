package com.sqx.app.welfare.house.job;

import com.sqx.app.welfare.house.service.WelfareHouseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class WelfareHouseDrawScheduler {

    @Resource
    private WelfareHouseService welfareHouseService;

    @Scheduled(cron = "0 * * * * ?")
    public void drawDueTimedHouses() {
        try {
            welfareHouseService.drawDueTimedHouses();
        } catch (Exception e) {
            log.warn("赏屋定时开奖任务执行异常", e);
        }
    }
}
