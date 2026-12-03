package com.sqx.app.workbench.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.account.db.service.ICancelAccountService;
import com.sqx.app.account.domain.entity.CancelAccount;
import com.sqx.app.cabinet.delivery.db.service.IDeliveryApplyService;
import com.sqx.app.cabinet.delivery.domain.entity.DeliveryApply;
import com.sqx.app.customer.chat.db.service.ICustomerChatMessageService;
import com.sqx.app.customer.chat.domain.entity.CustomerChatMessage;
import com.sqx.app.feedback.db.service.IFeedbackService;
import com.sqx.app.feedback.domain.entity.Feedback;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.mall.order.enums.MallOrderStatus;
import com.sqx.app.mall.order.refund.db.service.IMallRefundService;
import com.sqx.app.mall.order.refund.domain.entity.MallRefund;
import com.sqx.app.mall.order.refund.enums.MallRefundStatus;
import com.sqx.app.referral.withdraw.db.service.IWithdrawRecordService;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawRecord;
import com.sqx.app.workbench.service.AdminMenuBadgeService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminMenuBadgeServiceImpl implements AdminMenuBadgeService {

    private static final int CUSTOMER_SENDER_USER = 1;
    private static final int DELIVERY_PENDING = 0;
    private static final int WITHDRAW_PENDING = 0;
    private static final int CANCEL_ACCOUNT_PENDING = 0;

    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IMallRefundService iMallRefundService;
    @Resource
    private IFeedbackService iFeedbackService;
    @Resource
    private IDeliveryApplyService iDeliveryApplyService;
    @Resource
    private IWithdrawRecordService iWithdrawRecordService;
    @Resource
    private ICustomerChatMessageService iCustomerChatMessageService;
    @Resource
    private ICancelAccountService iCancelAccountService;

    @Override
    public Map<String, Long> menuBadges() {
        List<MallOrder> waitShipOrders = iMallOrderService.list(new LambdaQueryWrapper<MallOrder>()
                .eq(MallOrder::getStatus, MallOrderStatus.WAIT_SHIP.getCode())
                .select(MallOrder::getId, MallOrder::getShipRemindCount));
        long waitShip = waitShipOrders.size();
        long shipRemindTimes = waitShipOrders.stream()
                .mapToLong(order -> order.getShipRemindCount() == null ? 0L : order.getShipRemindCount())
                .sum();
        long shipRemindOrders = waitShipOrders.stream()
                .filter(order -> order.getShipRemindCount() != null && order.getShipRemindCount() > 0)
                .count();
        long cabinetDelivery = iDeliveryApplyService.count(new LambdaQueryWrapper<DeliveryApply>()
                .eq(DeliveryApply::getStatus, DELIVERY_PENDING));
        long pendingRefund = iMallRefundService.count(new LambdaQueryWrapper<MallRefund>()
                .eq(MallRefund::getStatus, MallRefundStatus.PENDING.getCode()));
        long pendingFeedback = iFeedbackService.count(new LambdaQueryWrapper<Feedback>()
                .eq(Feedback::getStatus, 0));
        long pendingWithdraw = iWithdrawRecordService.count(new LambdaQueryWrapper<WithdrawRecord>()
                .eq(WithdrawRecord::getStatus, WITHDRAW_PENDING));
        long customerUnread = iCustomerChatMessageService.count(new LambdaQueryWrapper<CustomerChatMessage>()
                .eq(CustomerChatMessage::getSenderType, CUSTOMER_SENDER_USER)
                .eq(CustomerChatMessage::getReadStatus, 0));
        long pendingCancelAccount = iCancelAccountService.count(new LambdaQueryWrapper<CancelAccount>()
                .eq(CancelAccount::getStatus, CANCEL_ACCOUNT_PENDING));

        Map<String, Long> badges = new LinkedHashMap<>();
        long mallTodo = waitShip + shipRemindTimes + cabinetDelivery + pendingRefund;
        long messageTodo = customerUnread;
        long contentTodo = pendingFeedback;

        badges.put("/business/mall-order", waitShip + shipRemindTimes + cabinetDelivery);
        badges.put("/business/mall-order?status=1", waitShip + shipRemindTimes);
        badges.put("/business/mall-order?status=1&shipRemind=1", shipRemindOrders);
        badges.put("/business/mall-order?tab=delivery&status=0", cabinetDelivery);
        badges.put("/business/mall-refund", pendingRefund);
        badges.put("/business/mall-refund?status=0", pendingRefund);
        badges.put("/mall", mallTodo);
        badges.put("/content/feedback", pendingFeedback);
        badges.put("/content/feedback?status=0", pendingFeedback);
        badges.put("/business/feedback", pendingFeedback);
        badges.put("/business/feedback?status=0", pendingFeedback);
        badges.put("/cancel-account", pendingCancelAccount);
        badges.put("/cancel-account?status=0", pendingCancelAccount);
        badges.put("/content/cancel-account", pendingCancelAccount);
        badges.put("/content/cancel-account?status=0", pendingCancelAccount);
        badges.put("/content", contentTodo);
        badges.put("/business/customer-chat", customerUnread);
        badges.put("/message", messageTodo);
        badges.put("/finance/withdraw-records", pendingWithdraw);
        badges.put("/finance/withdraw-records?status=0", pendingWithdraw);
        badges.put("/business/withdraw-records", pendingWithdraw);
        badges.put("/business/withdraw-records?status=0", pendingWithdraw);
        badges.put("/finance", pendingWithdraw);
        return badges;
    }
}
