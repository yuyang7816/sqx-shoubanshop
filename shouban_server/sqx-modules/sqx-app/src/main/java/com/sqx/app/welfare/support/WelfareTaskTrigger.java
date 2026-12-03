package com.sqx.app.welfare.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.mall.order.enums.MallOrderStatus;
import com.sqx.app.prize.draw.db.service.IDrawOrderService;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;
import com.sqx.app.prize.draw.enums.DrawOrderStatus;
import com.sqx.app.prize.draw.enums.DrawType;
import com.sqx.app.welfare.task.domain.bo.WelfareTaskReportBo;
import com.sqx.app.welfare.task.service.WelfareTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

@Slf4j
@Component
public class WelfareTaskTrigger {

    private static final int PLUS_DRAW_TARGET = 3;
    private static final int WEEKLY_MALL_TARGET = 3;

    @Resource
    private WelfareTaskService welfareTaskService;
    @Resource
    private IDrawOrderService iDrawOrderService;
    @Resource
    private IMallOrderService iMallOrderService;
    @Lazy
    @Resource
    private WelfareTaskTrigger self;

    public void onPlusDrawPaid(Long userId) {
        if (userId == null) {
            return;
        }
        reportSafely(userId, WelfareTaskCodes.FIRST_PLUS_DRAW);
        reportSafely(userId, WelfareTaskCodes.DAILY_PLUS_DRAW);
        if (countPaidPlusDraws(userId) >= PLUS_DRAW_TARGET) {
            reportSafely(userId, WelfareTaskCodes.PLUS_DRAW_3);
        }
    }

    public void onFirstMallOrder(Long userId) {
        reportSafely(userId, WelfareTaskCodes.FIRST_MALL_ORDER);
    }

    public void onMallOrderPaid(Long userId) {
        if (userId == null) {
            return;
        }
        if (countPaidMallOrdersThisWeek(userId) >= WEEKLY_MALL_TARGET) {
            reportSafely(userId, WelfareTaskCodes.WEEKLY_MALL_3);
        }
    }

    public void onInviteFriend(Long userId) {
        if (userId == null) {
            return;
        }
        reportSafely(userId, WelfareTaskCodes.INVITE_FRIEND);
        reportSafely(userId, WelfareTaskCodes.WEEKLY_INVITE);
    }

    private long countPaidPlusDraws(Long userId) {
        return iDrawOrderService.count(new LambdaQueryWrapper<DrawOrder>()
                .eq(DrawOrder::getUserId, userId)
                .eq(DrawOrder::getDrawType, DrawType.PLUS.getCode())
                .eq(DrawOrder::getStatus, DrawOrderStatus.DRAWN.getCode()));
    }

    private long countPaidMallOrdersThisWeek(Long userId) {
        LocalDate weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return iMallOrderService.count(new LambdaQueryWrapper<MallOrder>()
                .eq(MallOrder::getUserId, userId)
                .ne(MallOrder::getStatus, MallOrderStatus.WAIT_PAY.getCode())
                .ne(MallOrder::getStatus, MallOrderStatus.CANCELLED.getCode())
                .ge(MallOrder::getPayTime, weekStart.atStartOfDay()));
    }

    private void reportSafely(Long userId, String taskCode) {
        try {
            self.reportInNewTx(userId, taskCode);
        } catch (Exception e) {
            log.debug("福利任务埋点跳过: userId={}, taskCode={}, reason={}", userId, taskCode, e.getMessage());
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void reportInNewTx(Long userId, String taskCode) {
        WelfareTaskReportBo bo = new WelfareTaskReportBo();
        bo.setTaskCode(taskCode);
        welfareTaskService.report(userId, bo);
    }
}
