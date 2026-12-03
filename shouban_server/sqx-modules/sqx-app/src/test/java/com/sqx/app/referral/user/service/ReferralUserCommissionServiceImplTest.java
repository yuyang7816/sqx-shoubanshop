package com.sqx.app.referral.user.service;

import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.referral.support.ReferralInviteSupport;
import com.sqx.app.referral.user.service.impl.ReferralUserCommissionServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.system.db.service.ISysConfigService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ReferralUserCommissionServiceImplTest extends BaseUnitTest {

    @InjectMocks
    private ReferralUserCommissionServiceImpl referralUserCommissionService;

    @Mock
    private ISysConfigService iSysConfigService;
    @Mock
    private IUserService iUserService;
    @Mock
    private IMallOrderService iMallOrderService;
    @Mock
    private ReferralInviteSupport referralInviteSupport;
    @Mock
    private WelfareRewardGranter welfareRewardGranter;

    @Test
    public void should_skipCommission_when_orderMissing() {
        when(iMallOrderService.getById(1L)).thenReturn(null);
        referralUserCommissionService.saveUserCommission(1L);
        verify(welfareRewardGranter, never()).grantPlusCoinIfAbsent(anyLong(), any(), anyInt(), anyLong(), anyString());
    }

    @Test
    public void should_grantLevel1PlusCoin_when_inviterExists() {
        MallOrder order = new MallOrder();
        order.setId(1L);
        order.setUserId(100L);
        order.setPayAmount(new BigDecimal("200"));

        UserEntity buyer = new UserEntity();
        buyer.setUserId(100L);
        buyer.setSuperiorInvitationCode("INV001");

        UserEntity inviter = new UserEntity();
        inviter.setUserId(10L);
        inviter.setStatus(1);

        when(iMallOrderService.getById(1L)).thenReturn(order);
        when(iUserService.getById(100L)).thenReturn(buyer);
        when(referralInviteSupport.resolveByInvitationCode("INV001")).thenReturn(inviter);
        when(iSysConfigService.getConfigValue("biz_referral_commission_rate")).thenReturn("0.05");

        referralUserCommissionService.saveUserCommission(1L);

        verify(welfareRewardGranter).grantPlusCoinIfAbsent(eq(10L), eq(new BigDecimal("10.00")),
                eq(WelfareRewardGranter.BIZ_INVITE_ORDER_L1), eq(1L), eq("一级订单分佣"));
    }

    @Test
    public void should_useUserCommissionRate_when_inviterHasCustomRate() {
        MallOrder order = new MallOrder();
        order.setId(2L);
        order.setUserId(100L);
        order.setPayAmount(new BigDecimal("200"));

        UserEntity buyer = new UserEntity();
        buyer.setUserId(100L);
        buyer.setSuperiorInvitationCode("INV001");

        UserEntity inviter = new UserEntity();
        inviter.setUserId(10L);
        inviter.setStatus(1);
        inviter.setReferralCommissionRate(new BigDecimal("0.08"));

        when(iMallOrderService.getById(2L)).thenReturn(order);
        when(iUserService.getById(100L)).thenReturn(buyer);
        when(referralInviteSupport.resolveByInvitationCode("INV001")).thenReturn(inviter);

        referralUserCommissionService.saveUserCommission(2L);

        verify(welfareRewardGranter).grantPlusCoinIfAbsent(eq(10L), eq(new BigDecimal("16.00")),
                eq(WelfareRewardGranter.BIZ_INVITE_ORDER_L1), eq(2L), eq("一级订单分佣"));
        verify(iSysConfigService, never()).getConfigValue("biz_referral_commission_rate");
    }

    @Test
    public void should_grantLevel2PlusCoin_when_grandInviterExists() {
        MallOrder order = new MallOrder();
        order.setId(3L);
        order.setUserId(100L);
        order.setPayAmount(new BigDecimal("200"));

        UserEntity buyer = new UserEntity();
        buyer.setUserId(100L);
        buyer.setSuperiorInvitationCode("INV002");

        UserEntity level1Inviter = new UserEntity();
        level1Inviter.setUserId(20L);
        level1Inviter.setStatus(1);
        level1Inviter.setSuperiorInvitationCode("INV001");

        UserEntity level2Inviter = new UserEntity();
        level2Inviter.setUserId(10L);
        level2Inviter.setStatus(1);

        when(iMallOrderService.getById(3L)).thenReturn(order);
        when(iUserService.getById(100L)).thenReturn(buyer);
        when(referralInviteSupport.resolveByInvitationCode("INV002")).thenReturn(level1Inviter);
        when(referralInviteSupport.resolveByInvitationCode("INV001")).thenReturn(level2Inviter);
        when(iSysConfigService.getConfigValue("biz_referral_commission_rate")).thenReturn("0.05");
        when(iSysConfigService.getConfigValue("biz_referral_commission_rate_level2")).thenReturn("0.02");

        referralUserCommissionService.saveUserCommission(3L);

        verify(welfareRewardGranter).grantPlusCoinIfAbsent(eq(20L), eq(new BigDecimal("10.00")),
                eq(WelfareRewardGranter.BIZ_INVITE_ORDER_L1), eq(3L), eq("一级订单分佣"));
        verify(welfareRewardGranter).grantPlusCoinIfAbsent(eq(10L), eq(new BigDecimal("4.00")),
                eq(WelfareRewardGranter.BIZ_INVITE_ORDER_L2), eq(3L), eq("二级订单分佣"));
    }

    @Test
    public void should_useUserLevel2CommissionRate_when_grandInviterHasCustomRate() {
        MallOrder order = new MallOrder();
        order.setId(4L);
        order.setUserId(100L);
        order.setPayAmount(new BigDecimal("200"));

        UserEntity buyer = new UserEntity();
        buyer.setUserId(100L);
        buyer.setSuperiorInvitationCode("INV002");

        UserEntity level1Inviter = new UserEntity();
        level1Inviter.setUserId(20L);
        level1Inviter.setStatus(1);
        level1Inviter.setSuperiorInvitationCode("INV001");

        UserEntity level2Inviter = new UserEntity();
        level2Inviter.setUserId(10L);
        level2Inviter.setStatus(1);
        level2Inviter.setReferralCommissionRateLevel2(new BigDecimal("0.03"));

        when(iMallOrderService.getById(4L)).thenReturn(order);
        when(iUserService.getById(100L)).thenReturn(buyer);
        when(referralInviteSupport.resolveByInvitationCode("INV002")).thenReturn(level1Inviter);
        when(referralInviteSupport.resolveByInvitationCode("INV001")).thenReturn(level2Inviter);
        when(iSysConfigService.getConfigValue("biz_referral_commission_rate")).thenReturn("0.05");

        referralUserCommissionService.saveUserCommission(4L);

        verify(welfareRewardGranter).grantPlusCoinIfAbsent(eq(10L), eq(new BigDecimal("6.00")),
                eq(WelfareRewardGranter.BIZ_INVITE_ORDER_L2), eq(4L), eq("二级订单分佣"));
        verify(iSysConfigService, never()).getConfigValue("biz_referral_commission_rate_level2");
    }
}
