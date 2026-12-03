package com.sqx.app.referral.support;

import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.app.welfare.support.WelfareTaskTrigger;
import com.sqx.system.db.service.ISysConfigService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class InviteRewardTriggerTest extends BaseUnitTest {

    @InjectMocks
    private InviteRewardTrigger inviteRewardTrigger;

    @Mock
    private IUserService iUserService;
    @Mock
    private WelfareRewardGranter welfareRewardGranter;
    @Mock
    private WelfareTaskTrigger welfareTaskTrigger;
    @Mock
    private ISysConfigService iSysConfigService;

    private UserEntity inviter;
    private UserEntity newUser;

    @Before
    public void setUp() {
        when(iSysConfigService.getConfigValue(anyString())).thenReturn(null);
        inviter = new UserEntity();
        inviter.setUserId(10L);
        inviter.setInvitationCode("INV001");
        inviter.setStatus(1);

        newUser = new UserEntity();
        newUser.setUserId(20L);
        newUser.setSuperiorInvitationCode("INV001");
    }

    @Test
    public void should_skipRegisterReward_when_noSuperiorCode() {
        newUser.setSuperiorInvitationCode(null);
        inviteRewardTrigger.onRegister(newUser);
        verify(welfareRewardGranter, never()).grantPlusCoinIfAbsent(anyLong(), any(), anyInt(), anyLong(), anyString());
    }

    @Test
    public void should_grantBothSides_when_registerWithValidInviteCode() {
        when(iUserService.getOne(any())).thenReturn(inviter);

        inviteRewardTrigger.onRegister(newUser);

        verify(welfareRewardGranter).grantPlusCoinIfAbsent(eq(10L), any(BigDecimal.class),
                eq(WelfareRewardGranter.BIZ_INVITE), eq(20L), eq("邀请注册奖励"));
        verify(welfareRewardGranter).grantPlusCoinIfAbsent(eq(20L), any(BigDecimal.class),
                eq(WelfareRewardGranter.BIZ_INVITE), eq(10L), eq("注册邀请奖励"));
        verify(welfareTaskTrigger).onInviteFriend(10L);
    }

    @Test
    public void should_grantInviter_when_firstMallOrder() {
        UserEntity buyer = new UserEntity();
        buyer.setUserId(30L);
        buyer.setSuperiorInvitationCode("INV001");
        when(iUserService.getById(30L)).thenReturn(buyer);
        when(iUserService.getOne(any())).thenReturn(inviter);

        inviteRewardTrigger.onFirstMallOrder(30L, 100L);

        verify(welfareRewardGranter).grantPlusCoinIfAbsent(eq(10L), any(BigDecimal.class),
                eq(WelfareRewardGranter.BIZ_INVITE), eq(100L), eq("邀请首单奖励"));
    }

    @Test
    public void should_grantInviter_when_plusDrawPaid() {
        UserEntity buyer = new UserEntity();
        buyer.setUserId(40L);
        buyer.setSuperiorInvitationCode("INV001");
        when(iUserService.getById(40L)).thenReturn(buyer);
        when(iUserService.getOne(any())).thenReturn(inviter);

        inviteRewardTrigger.onPlusDrawPaid(40L, 200L);

        verify(welfareRewardGranter).grantPlusCoinIfAbsent(eq(10L), any(BigDecimal.class),
                eq(WelfareRewardGranter.BIZ_INVITE), eq(200L), eq("邀请抽奖奖励"));
    }
}
