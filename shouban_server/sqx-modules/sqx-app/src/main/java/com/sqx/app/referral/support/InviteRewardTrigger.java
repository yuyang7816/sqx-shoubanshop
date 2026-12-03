package com.sqx.app.referral.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.app.welfare.support.WelfareTaskTrigger;
import com.sqx.system.db.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * 邀请奖励统一触发器：注册 / 首单 / 抽奖 PLUS 币奖励。
 */
@Slf4j
@Component
public class InviteRewardTrigger {

    private static final String KEY_REGISTER_REWARD = "invite_register_reward";
    private static final String KEY_FIRST_MALL_ORDER_REWARD = "invite_first_mall_order_reward";
    private static final String KEY_PLUS_DRAW_REWARD = "invite_plus_draw_reward";

    @Resource
    private IUserService iUserService;
    @Resource
    private WelfareRewardGranter welfareRewardGranter;
    @Resource
    private WelfareTaskTrigger welfareTaskTrigger;
    @Resource
    private ISysConfigService iSysConfigService;

    /**
     * 被邀请人注册成功：双方发放 PLUS 币，并触发邀请福利任务。
     */
    public void onRegister(UserEntity newUser) {
        if (newUser == null || StringUtils.isBlank(newUser.getSuperiorInvitationCode())) {
            return;
        }
        UserEntity inviter = resolveInviter(newUser.getSuperiorInvitationCode());
        if (inviter == null) {
            log.info("邀请码无效，跳过邀请奖励: {}", newUser.getSuperiorInvitationCode());
            return;
        }
        BigDecimal reward = readRewardAmount(KEY_REGISTER_REWARD, "100");
        welfareRewardGranter.grantPlusCoinIfAbsent(inviter.getUserId(), reward, WelfareRewardGranter.BIZ_INVITE,
                newUser.getUserId(), "邀请注册奖励");
        welfareRewardGranter.grantPlusCoinIfAbsent(newUser.getUserId(), reward, WelfareRewardGranter.BIZ_INVITE,
                inviter.getUserId(), "注册邀请奖励");
        welfareTaskTrigger.onInviteFriend(inviter.getUserId());
    }

    /**
     * 被邀请人首笔商城订单支付成功：邀请人获得 PLUS 币。
     */
    public void onFirstMallOrder(Long buyerUserId, Long orderId) {
        UserEntity inviter = resolveInviterByBuyer(buyerUserId);
        if (inviter == null || orderId == null) {
            return;
        }
        BigDecimal reward = readRewardAmount(KEY_FIRST_MALL_ORDER_REWARD, "50");
        welfareRewardGranter.grantPlusCoinIfAbsent(inviter.getUserId(), reward, WelfareRewardGranter.BIZ_INVITE,
                orderId, "邀请首单奖励");
    }

    /**
     * 被邀请人 PLUS 赏抽奖订单支付成功：邀请人获得 PLUS 币。
     */
    public void onPlusDrawPaid(Long buyerUserId, Long drawOrderId) {
        UserEntity inviter = resolveInviterByBuyer(buyerUserId);
        if (inviter == null || drawOrderId == null) {
            return;
        }
        BigDecimal reward = readRewardAmount(KEY_PLUS_DRAW_REWARD, "30");
        welfareRewardGranter.grantPlusCoinIfAbsent(inviter.getUserId(), reward, WelfareRewardGranter.BIZ_INVITE,
                drawOrderId, "邀请抽奖奖励");
    }

    private UserEntity resolveInviterByBuyer(Long buyerUserId) {
        if (buyerUserId == null) {
            return null;
        }
        UserEntity buyer = iUserService.getById(buyerUserId);
        if (buyer == null || StringUtils.isBlank(buyer.getSuperiorInvitationCode())) {
            return null;
        }
        return resolveInviter(buyer.getSuperiorInvitationCode());
    }

    private UserEntity resolveInviter(String invitationCode) {
        UserEntity inviter = iUserService.getOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getInvitationCode, invitationCode)
                .last("limit 1"));
        if (inviter == null || !Integer.valueOf(1).equals(inviter.getStatus())) {
            return null;
        }
        return inviter;
    }

    private BigDecimal readRewardAmount(String configKey, String defaultValue) {
        String val = iSysConfigService.getConfigValue(configKey);
        if (StringUtils.isBlank(val)) {
            return new BigDecimal(defaultValue);
        }
        try {
            return new BigDecimal(val);
        } catch (NumberFormatException e) {
            return new BigDecimal(defaultValue);
        }
    }
}
