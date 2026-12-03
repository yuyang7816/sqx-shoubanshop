package com.sqx.app.workbench.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.account.db.service.ICancelAccountService;
import com.sqx.app.account.domain.entity.CancelAccount;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.cabinet.bag.db.service.ICabinetItemService;
import com.sqx.app.cabinet.bag.domain.entity.CabinetItem;
import com.sqx.app.cabinet.delivery.db.service.IDeliveryApplyService;
import com.sqx.app.cabinet.delivery.domain.entity.DeliveryApply;
import com.sqx.app.coupon.db.service.ICouponTemplateService;
import com.sqx.app.coupon.db.service.IUserCouponService;
import com.sqx.app.coupon.domain.entity.CouponTemplate;
import com.sqx.app.coupon.domain.entity.UserCoupon;
import com.sqx.app.feedback.db.service.IFeedbackService;
import com.sqx.app.feedback.domain.entity.Feedback;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.mall.order.enums.MallOrderStatus;
import com.sqx.app.mall.order.refund.db.service.IMallRefundService;
import com.sqx.app.mall.order.refund.domain.entity.MallRefund;
import com.sqx.app.mall.order.refund.enums.MallRefundStatus;
import com.sqx.app.prize.draw.db.service.IDrawOrderService;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;
import com.sqx.app.prize.draw.enums.DrawOrderStatus;
import com.sqx.app.prize.fan.db.service.IPrizeFanBoxService;
import com.sqx.app.prize.fan.db.service.IPrizeFanPackService;
import com.sqx.app.prize.fan.domain.entity.PrizeFanBox;
import com.sqx.app.prize.fan.domain.entity.PrizeFanPack;
import com.sqx.app.prize.plus.db.service.IPrizePlusPackService;
import com.sqx.app.prize.plus.domain.entity.PrizePlusPack;
import com.sqx.app.referral.withdraw.db.service.IWithdrawRecordService;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawRecord;
import com.sqx.app.welfare.cdk.db.service.IWelfareCdkRecordService;
import com.sqx.app.welfare.cdk.db.service.IWelfareCdkService;
import com.sqx.app.welfare.cdk.domain.entity.WelfareCdk;
import com.sqx.app.welfare.cdk.domain.entity.WelfareCdkRecord;
import com.sqx.app.welfare.house.db.service.IWelfareHouseService;
import com.sqx.app.welfare.house.domain.entity.WelfareHouse;
import com.sqx.app.welfare.task.db.service.IWelfareTaskService;
import com.sqx.app.welfare.task.db.service.IWelfareUserTaskService;
import com.sqx.app.welfare.task.domain.entity.WelfareTask;
import com.sqx.app.welfare.task.domain.entity.WelfareUserTask;
import com.sqx.app.workbench.domain.vo.DashboardStatItemVo;
import com.sqx.app.workbench.domain.vo.DashboardTabVo;
import com.sqx.app.workbench.domain.vo.DashboardTabsVo;
import com.sqx.app.workbench.service.AdminDashboardService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private static final int USER_STATUS_DISABLED = 2;
    private static final int COUPON_AVAILABLE = 0;
    private static final int COUPON_USED = 1;
    private static final int TEMPLATE_ENABLED = 1;
    private static final int CDK_ENABLED = 1;
    private static final int FAN_ON_SHELF = 1;
    private static final int FAN_BOX_ACTIVE = 0;
    private static final int HOUSE_IN_PROGRESS = 1;
    private static final int TASK_UNFINISHED = 0;
    private static final int TASK_CLAIMABLE = 1;
    private static final int TASK_FINISHED = 2;
    private static final int PENDING = 0;
    private static final int CABINET_IN_BAG = 0;

    @Resource
    private IUserService iUserService;
    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IDrawOrderService iDrawOrderService;
    @Resource
    private IWelfareTaskService iWelfareTaskService;
    @Resource
    private IWelfareUserTaskService iWelfareUserTaskService;
    @Resource
    private IPrizeFanPackService iPrizeFanPackService;
    @Resource
    private IPrizeFanBoxService iPrizeFanBoxService;
    @Resource
    private IPrizePlusPackService iPrizePlusPackService;
    @Resource
    private IWelfareHouseService iWelfareHouseService;
    @Resource
    private ICouponTemplateService iCouponTemplateService;
    @Resource
    private IUserCouponService iUserCouponService;
    @Resource
    private IWelfareCdkService iWelfareCdkService;
    @Resource
    private IWelfareCdkRecordService iWelfareCdkRecordService;
    @Resource
    private IFeedbackService iFeedbackService;
    @Resource
    private ICabinetItemService iCabinetItemService;
    @Resource
    private IWithdrawRecordService iWithdrawRecordService;
    @Resource
    private IMallRefundService iMallRefundService;
    @Resource
    private ICancelAccountService iCancelAccountService;
    @Resource
    private IDeliveryApplyService iDeliveryApplyService;

    @Override
    public DashboardTabsVo dashboardTabs() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        DashboardTabsVo vo = new DashboardTabsVo();
        vo.setUser(buildUserTab(todayStart));
        vo.setOrder(buildOrderTab(todayStart));
        vo.setTask(buildTaskTab(todayStart));
        vo.setStore(buildStoreTab());
        vo.setCoupon(buildCouponTab());
        vo.setExchange(buildExchangeTab(todayStart));
        vo.setPending(buildPendingTab());
        return vo;
    }

    private DashboardTabVo buildUserTab(LocalDateTime todayStart) {
        long totalUser = iUserService.count();
        long dailyNewUser = iUserService.count(new LambdaQueryWrapper<UserEntity>()
                .ge(UserEntity::getCreateTime, todayStart));
        long disabledUser = iUserService.count(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getStatus, USER_STATUS_DISABLED));
        long invitedUser = iUserService.count(new LambdaQueryWrapper<UserEntity>()
                .isNotNull(UserEntity::getSuperiorInvitationCode)
                .ne(UserEntity::getSuperiorInvitationCode, StringUtils.EMPTY));
        return tab(Arrays.asList(
                item("总用户数", totalUser),
                item("当日新增", dailyNewUser),
                item("禁用用户", disabledUser),
                item("受邀用户", invitedUser)
        ));
    }

    private DashboardTabVo buildOrderTab(LocalDateTime todayStart) {
        long mallTotal = iMallOrderService.count();
        long mallToday = iMallOrderService.count(new LambdaQueryWrapper<MallOrder>()
                .ge(MallOrder::getCreateTime, todayStart));
        long mallWaitPay = countMallOrder(MallOrderStatus.WAIT_PAY.getCode());
        long mallWaitShip = countMallOrder(MallOrderStatus.WAIT_SHIP.getCode());
        long mallCompleted = countMallOrder(MallOrderStatus.COMPLETED.getCode());
        long drawTotal = iDrawOrderService.count();
        long drawToday = iDrawOrderService.count(new LambdaQueryWrapper<DrawOrder>()
                .ge(DrawOrder::getCreateTime, todayStart));
        long drawWaitPay = countDrawOrder(DrawOrderStatus.WAIT_PAY.getCode());
        long drawDrawn = countDrawOrder(DrawOrderStatus.DRAWN.getCode());
        return tab(Arrays.asList(
                item("商城订单", mallTotal),
                item("当日商城单", mallToday),
                item("待支付商城单", mallWaitPay),
                item("待发货商城单", mallWaitShip),
                item("已完成商城单", mallCompleted),
                item("抽奖订单", drawTotal),
                item("当日抽奖单", drawToday),
                item("待支付抽奖单", drawWaitPay),
                item("已开奖抽奖单", drawDrawn)
        ));
    }

    private DashboardTabVo buildTaskTab(LocalDateTime todayStart) {
        long taskTotal = iWelfareTaskService.count();
        long unfinished = iWelfareUserTaskService.count(new LambdaQueryWrapper<WelfareUserTask>()
                .eq(WelfareUserTask::getStatus, TASK_UNFINISHED));
        long claimable = iWelfareUserTaskService.count(new LambdaQueryWrapper<WelfareUserTask>()
                .eq(WelfareUserTask::getStatus, TASK_CLAIMABLE));
        long finished = iWelfareUserTaskService.count(new LambdaQueryWrapper<WelfareUserTask>()
                .eq(WelfareUserTask::getStatus, TASK_FINISHED));
        long todayFinished = iWelfareUserTaskService.count(new LambdaQueryWrapper<WelfareUserTask>()
                .eq(WelfareUserTask::getStatus, TASK_FINISHED)
                .ge(WelfareUserTask::getCompleteTime, todayStart));
        return tab(Arrays.asList(
                item("任务配置数", taskTotal),
                item("未完成记录", unfinished),
                item("待领取记录", claimable),
                item("已完成记录", finished),
                item("当日完成", todayFinished)
        ));
    }

    private DashboardTabVo buildStoreTab() {
        long fanPackTotal = iPrizeFanPackService.count();
        long fanPackOnShelf = iPrizeFanPackService.count(new LambdaQueryWrapper<PrizeFanPack>()
                .eq(PrizeFanPack::getStatus, FAN_ON_SHELF));
        long fanBoxTotal = iPrizeFanBoxService.count();
        long fanBoxActive = iPrizeFanBoxService.count(new LambdaQueryWrapper<PrizeFanBox>()
                .eq(PrizeFanBox::getStatus, FAN_BOX_ACTIVE));
        long plusPackTotal = iPrizePlusPackService.count();
        long plusPackOnShelf = iPrizePlusPackService.count(new LambdaQueryWrapper<PrizePlusPack>()
                .eq(PrizePlusPack::getStatus, FAN_ON_SHELF));
        long houseTotal = iWelfareHouseService.count();
        long houseRunning = iWelfareHouseService.count(new LambdaQueryWrapper<WelfareHouse>()
                .eq(WelfareHouse::getStatus, HOUSE_IN_PROGRESS));
        return tab(Arrays.asList(
                item("一番赏套数", fanPackTotal),
                item("上架一番赏", fanPackOnShelf),
                item("一番赏箱数", fanBoxTotal),
                item("进行中赏箱", fanBoxActive),
                item("PLUS赏套数", plusPackTotal),
                item("上架PLUS赏", plusPackOnShelf),
                item("福利屋总数", houseTotal),
                item("进行中福利屋", houseRunning)
        ));
    }

    private DashboardTabVo buildCouponTab() {
        long templateTotal = iCouponTemplateService.count();
        long templateEnabled = iCouponTemplateService.count(new LambdaQueryWrapper<CouponTemplate>()
                .eq(CouponTemplate::getStatus, TEMPLATE_ENABLED));
        long userCouponTotal = iUserCouponService.count();
        long available = iUserCouponService.count(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getStatus, COUPON_AVAILABLE));
        long used = iUserCouponService.count(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getStatus, COUPON_USED));
        return tab(Arrays.asList(
                item("券模板总数", templateTotal),
                item("启用模板", templateEnabled),
                item("已发放券", userCouponTotal),
                item("未使用券", available),
                item("已使用券", used)
        ));
    }

    private DashboardTabVo buildExchangeTab(LocalDateTime todayStart) {
        long cdkTotal = iWelfareCdkService.count();
        long cdkEnabled = iWelfareCdkService.count(new LambdaQueryWrapper<WelfareCdk>()
                .eq(WelfareCdk::getStatus, CDK_ENABLED));
        long redeemTotal = iWelfareCdkRecordService.count();
        long redeemToday = iWelfareCdkRecordService.count(new LambdaQueryWrapper<WelfareCdkRecord>()
                .ge(WelfareCdkRecord::getRedeemTime, todayStart));
        return tab(Arrays.asList(
                item("CDK总数", cdkTotal),
                item("启用CDK", cdkEnabled),
                item("累计兑换", redeemTotal),
                item("当日兑换", redeemToday)
        ));
    }

    private DashboardTabVo buildPendingTab() {
        long pendingFeedback = iFeedbackService.count(new LambdaQueryWrapper<Feedback>()
                .eq(Feedback::getStatus, PENDING));
        long pendingCabinetBag = iCabinetItemService.count(new LambdaQueryWrapper<CabinetItem>()
                .eq(CabinetItem::getStatus, CABINET_IN_BAG));
        long pendingDelivery = iDeliveryApplyService.count(new LambdaQueryWrapper<DeliveryApply>()
                .eq(DeliveryApply::getStatus, PENDING));
        long pendingWithdraw = iWithdrawRecordService.count(new LambdaQueryWrapper<WithdrawRecord>()
                .eq(WithdrawRecord::getStatus, PENDING));
        long pendingRefund = iMallRefundService.count(new LambdaQueryWrapper<MallRefund>()
                .eq(MallRefund::getStatus, MallRefundStatus.PENDING.getCode()));
        long pendingCancelAccount = iCancelAccountService.count(new LambdaQueryWrapper<CancelAccount>()
                .eq(CancelAccount::getStatus, PENDING));
        return tab(Arrays.asList(
                item("待处理反馈", pendingFeedback),
                item("待发货赏袋", pendingCabinetBag),
                item("待处理发货申请", pendingDelivery),
                item("待审核提现", pendingWithdraw),
                item("待处理退款", pendingRefund),
                item("待审核注销", pendingCancelAccount)
        ));
    }

    private long countMallOrder(int status) {
        return iMallOrderService.count(new LambdaQueryWrapper<MallOrder>()
                .eq(MallOrder::getStatus, status));
    }

    private long countDrawOrder(int status) {
        return iDrawOrderService.count(new LambdaQueryWrapper<DrawOrder>()
                .eq(DrawOrder::getStatus, status));
    }

    private DashboardTabVo tab(List<DashboardStatItemVo> list) {
        DashboardTabVo tab = new DashboardTabVo();
        tab.setList(list);
        tab.setTotal(list.stream().mapToLong(item -> item.getValue() == null ? 0L : item.getValue()).sum());
        return tab;
    }

    private DashboardStatItemVo item(String name, long value) {
        DashboardStatItemVo stat = new DashboardStatItemVo();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }
}
