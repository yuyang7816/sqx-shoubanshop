package com.sqx.app.welfare.cdk.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.welfare.cdk.db.service.IWelfareCdkRecordService;
import com.sqx.app.welfare.cdk.db.service.IWelfareCdkService;
import com.sqx.app.welfare.cdk.domain.bo.CdkRedeemBo;
import com.sqx.app.welfare.cdk.domain.entity.WelfareCdk;
import com.sqx.app.welfare.cdk.service.impl.CdkRedeemServiceImpl;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CdkRedeemServiceTest extends BaseUnitTest {

    @InjectMocks
    private CdkRedeemServiceImpl cdkRedeemService;

    @Mock
    private IWelfareCdkService iWelfareCdkService;
    @Mock
    private IWelfareCdkRecordService iWelfareCdkRecordService;
    @Mock
    private WelfareRewardGranter welfareRewardGranter;

    @BeforeClass
    public static void initEntity() {
        initTableInfo(WelfareCdk.class);
    }

    @Test
    public void should_redeem_when_cdkValid() {
        WelfareCdk cdk = buildValidCdk(1L, "TEST2026", 10, 0);
        when(iWelfareCdkService.getOne(any())).thenReturn(cdk);
        when(iWelfareCdkRecordService.count(any())).thenReturn(0L);
        when(iWelfareCdkService.update(any(Wrapper.class))).thenReturn(true);

        CdkRedeemBo bo = new CdkRedeemBo();
        bo.setCode("TEST2026");
        assertNotNull(cdkRedeemService.redeem(100L, bo));
        verify(welfareRewardGranter).grant(eq(100L), eq(1), eq("100"),
                eq(WelfareRewardGranter.BIZ_CDK), eq(1L), anyString());
        verify(iWelfareCdkRecordService).save(any());
    }

    @Test
    public void should_trimCode_when_redeeming() {
        WelfareCdk cdk = buildValidCdk(1L, "TRIM2026", 10, 0);
        when(iWelfareCdkService.getOne(any())).thenReturn(cdk);
        when(iWelfareCdkRecordService.count(any())).thenReturn(0L);
        when(iWelfareCdkService.update(any(Wrapper.class))).thenReturn(true);

        CdkRedeemBo bo = new CdkRedeemBo();
        bo.setCode("  TRIM2026  ");
        cdkRedeemService.redeem(100L, bo);
        verify(iWelfareCdkService).getOne(any());
    }

    @Test(expected = BizException.class)
    public void should_rejectRedeem_when_cdkExpired() {
        WelfareCdk cdk = buildValidCdk(2L, "EXPIRED", 10, 0);
        cdk.setEndTime(LocalDateTime.now().minusDays(1));
        when(iWelfareCdkService.getOne(any())).thenReturn(cdk);
        CdkRedeemBo bo = new CdkRedeemBo();
        bo.setCode("EXPIRED");
        try {
            cdkRedeemService.redeem(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_CDK_EXPIRED.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectRedeem_when_cdkUsedUp() {
        WelfareCdk cdk = buildValidCdk(3L, "USEDUP", 1, 1);
        when(iWelfareCdkService.getOne(any())).thenReturn(cdk);
        CdkRedeemBo bo = new CdkRedeemBo();
        bo.setCode("USEDUP");
        try {
            cdkRedeemService.redeem(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_CDK_EXHAUSTED.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectRedeem_when_alreadyRedeemed() {
        WelfareCdk cdk = buildValidCdk(4L, "ONCE", 10, 0);
        when(iWelfareCdkService.getOne(any())).thenReturn(cdk);
        when(iWelfareCdkRecordService.count(any())).thenReturn(1L);
        CdkRedeemBo bo = new CdkRedeemBo();
        bo.setCode("ONCE");
        try {
            cdkRedeemService.redeem(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_CDK_ALREADY_REDEEMED.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectRedeem_when_cdkNotFound() {
        when(iWelfareCdkService.getOne(any())).thenReturn(null);
        CdkRedeemBo bo = new CdkRedeemBo();
        bo.setCode("INVALID");
        try {
            cdkRedeemService.redeem(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_CDK_NOT_FOUND.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectRedeem_when_cdkDisabled() {
        WelfareCdk cdk = buildValidCdk(5L, "DISABLED", 10, 0);
        cdk.setStatus(0);
        when(iWelfareCdkService.getOne(any())).thenReturn(cdk);
        CdkRedeemBo bo = new CdkRedeemBo();
        bo.setCode("DISABLED");
        try {
            cdkRedeemService.redeem(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_CDK_DISABLED.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectRedeem_when_notYetStarted() {
        WelfareCdk cdk = buildValidCdk(6L, "FUTURE", 10, 0);
        cdk.setStartTime(LocalDateTime.now().plusDays(1));
        when(iWelfareCdkService.getOne(any())).thenReturn(cdk);
        CdkRedeemBo bo = new CdkRedeemBo();
        bo.setCode("FUTURE");
        try {
            cdkRedeemService.redeem(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_CDK_NOT_STARTED.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectRedeem_when_optimisticLockFails() {
        WelfareCdk cdk = buildValidCdk(7L, "CONFLICT", 10, 0);
        when(iWelfareCdkService.getOne(any())).thenReturn(cdk);
        when(iWelfareCdkRecordService.count(any())).thenReturn(0L);
        when(iWelfareCdkService.update(any(Wrapper.class))).thenReturn(false);
        CdkRedeemBo bo = new CdkRedeemBo();
        bo.setCode("CONFLICT");
        try {
            cdkRedeemService.redeem(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_CDK_NOT_AVAILABLE.getCode(), e.getErrorCode().getCode());
            verify(iWelfareCdkRecordService, never()).save(any());
            throw e;
        }
    }

    private WelfareCdk buildValidCdk(Long id, String code, int totalCount, int usedCount) {
        WelfareCdk cdk = new WelfareCdk();
        cdk.setId(id);
        cdk.setCode(code);
        cdk.setRewardType(1);
        cdk.setRewardValue("100");
        cdk.setStatus(1);
        cdk.setTotalCount(totalCount);
        cdk.setUsedCount(usedCount);
        cdk.setStartTime(LocalDateTime.now().minusDays(1));
        cdk.setEndTime(LocalDateTime.now().plusDays(1));
        return cdk;
    }
}
