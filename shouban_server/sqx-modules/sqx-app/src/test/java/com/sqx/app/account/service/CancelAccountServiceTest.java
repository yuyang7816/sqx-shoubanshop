package com.sqx.app.account.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.account.db.service.ICancelAccountService;
import com.sqx.app.account.domain.bo.CancelAccountCommitBO;
import com.sqx.app.account.domain.entity.CancelAccount;
import com.sqx.app.account.service.impl.CancelAccountServiceImpl;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CancelAccountServiceTest extends BaseUnitTest {

    @InjectMocks
    private CancelAccountServiceImpl cancelAccountService;

    @Mock
    private ICancelAccountService iCancelAccountService;
    @Mock
    private IUserService iUserService;

    @Test
    public void should_create_cooling_request_on_first_commit() {
        UserEntity user = new UserEntity();
        user.setUserId(100L);
        user.setStatus(1);
        when(iUserService.getById(100L)).thenReturn(user);
        when(iCancelAccountService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(iCancelAccountService.save(any(CancelAccount.class))).thenReturn(true);

        CancelAccountCommitBO bo = new CancelAccountCommitBO();
        bo.setContent("我要注销账号");
        cancelAccountService.commit(100L, bo);

        ArgumentCaptor<CancelAccount> captor = ArgumentCaptor.forClass(CancelAccount.class);
        verify(iCancelAccountService).save(captor.capture());
        CancelAccount saved = captor.getValue();
        assertEquals(Integer.valueOf(0), saved.getStatus());
        assertNotNull(saved.getCoolingEndTime());
        verify(iUserService, never()).updateById(any(UserEntity.class));
    }

    @Test
    public void should_reset_cooling_period_when_pending_request_recommitted() {
        UserEntity user = new UserEntity();
        user.setUserId(100L);
        user.setStatus(1);
        when(iUserService.getById(100L)).thenReturn(user);

        CancelAccount pending = new CancelAccount();
        pending.setId(5L);
        pending.setUserId(100L);
        pending.setStatus(0);
        pending.setApplyTime(LocalDateTime.now().minusDays(1));
        pending.setCoolingEndTime(LocalDateTime.now().plusDays(2));
        when(iCancelAccountService.getOne(any(LambdaQueryWrapper.class))).thenReturn(pending);
        when(iCancelAccountService.updateById(any(CancelAccount.class))).thenReturn(true);

        cancelAccountService.commit(100L, new CancelAccountCommitBO());

        ArgumentCaptor<CancelAccount> captor = ArgumentCaptor.forClass(CancelAccount.class);
        verify(iCancelAccountService).updateById(captor.capture());
        CancelAccount updated = captor.getValue();
        assertEquals(Integer.valueOf(0), updated.getStatus());
        assertNotNull(updated.getCoolingEndTime());
        verify(iCancelAccountService, never()).save(any(CancelAccount.class));
        verify(iUserService, never()).updateById(any(UserEntity.class));
    }

    @Test(expected = BizException.class)
    public void should_reject_disabled_user() {
        UserEntity user = new UserEntity();
        user.setUserId(100L);
        user.setStatus(2);
        when(iUserService.getById(100L)).thenReturn(user);
        cancelAccountService.commit(100L, new CancelAccountCommitBO());
    }
}
