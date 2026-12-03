package com.sqx.app.coupon.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.coupon.db.service.ICouponTemplateService;
import com.sqx.app.coupon.db.service.IUserCouponService;
import com.sqx.app.coupon.domain.entity.CouponTemplate;
import com.sqx.app.coupon.domain.entity.UserCoupon;
import com.sqx.app.coupon.service.impl.CouponServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CouponServiceTest extends BaseUnitTest {

    @InjectMocks
    private CouponServiceImpl couponService;

    @Mock
    private IUserCouponService iUserCouponService;
    @Mock
    private ICouponTemplateService iCouponTemplateService;

    private UserCoupon availableCoupon;

    @BeforeClass
    public static void initEntity() {
        initTableInfo(UserCoupon.class);
    }

    @Before
    public void setUp() {
        availableCoupon = new UserCoupon();
        availableCoupon.setId(1L);
        availableCoupon.setUserId(100L);
        availableCoupon.setTemplateId(10L);
        availableCoupon.setAmount(new BigDecimal("10"));
        availableCoupon.setThreshold(new BigDecimal("50"));
        availableCoupon.setStatus(0);
    }

    @Test
    public void should_returnNull_when_couponIdIsNull() {
        assertNull(couponService.validateForOrder(100L, null, new BigDecimal("100")));
    }

    @Test(expected = BizException.class)
    public void should_throw_when_couponNotOwned() {
        when(iUserCouponService.getById(1L)).thenReturn(availableCoupon);
        couponService.validateForOrder(200L, 1L, new BigDecimal("100"));
    }

    @Test(expected = BizException.class)
    public void should_throw_when_thresholdNotMet() {
        when(iUserCouponService.getById(1L)).thenReturn(availableCoupon);
        CouponTemplate template = new CouponTemplate();
        template.setId(10L);
        template.setStatus(1);
        when(iCouponTemplateService.getById(10L)).thenReturn(template);
        try {
            couponService.validateForOrder(100L, 1L, new BigDecimal("30"));
        } catch (BizException ex) {
            assertEquals(AppError.COUPON_THRESHOLD_NOT_MET.getMessage(), ex.getMessage());
            throw ex;
        }
    }

    @Test
    public void should_validate_when_couponUsable() {
        when(iUserCouponService.getById(1L)).thenReturn(availableCoupon);
        CouponTemplate template = new CouponTemplate();
        template.setId(10L);
        template.setStatus(1);
        when(iCouponTemplateService.getById(10L)).thenReturn(template);
        UserCoupon result = couponService.validateForOrder(100L, 1L, new BigDecimal("100"));
        assertEquals(availableCoupon.getId(), result.getId());
    }

    @Test
    public void should_redeem_when_couponAvailable() {
        when(iUserCouponService.update(any(Wrapper.class))).thenReturn(true);
        couponService.redeem(1L, 99L);
        verify(iUserCouponService).update(any(Wrapper.class));
    }

    @Test(expected = BizException.class)
    public void should_throw_when_redeemAlreadyUsed() {
        when(iUserCouponService.update(any(Wrapper.class))).thenReturn(false);
        couponService.redeem(1L, 99L);
    }

    @Test(expected = BizException.class)
    public void should_throw_when_templateExpired() {
        CouponTemplate template = new CouponTemplate();
        template.setId(10L);
        template.setStatus(1);
        template.setAmount(new BigDecimal("10"));
        template.setThreshold(BigDecimal.ZERO);
        template.setEndTime(LocalDateTime.now().minusDays(1));
        when(iCouponTemplateService.getById(10L)).thenReturn(template);
        couponService.receive(100L, 10L);
    }

    @Test(expected = BizException.class)
    public void should_throw_when_validateTemplateExpired() {
        when(iUserCouponService.getById(1L)).thenReturn(availableCoupon);
        CouponTemplate template = new CouponTemplate();
        template.setId(10L);
        template.setStatus(1);
        template.setEndTime(LocalDateTime.now().minusDays(1));
        when(iCouponTemplateService.getById(10L)).thenReturn(template);
        couponService.validateForOrder(100L, 1L, new BigDecimal("100"));
    }

    @Test
    public void should_throwTemplateNotFound_when_receiveMissingTemplate() {
        when(iCouponTemplateService.getById(99L)).thenReturn(null);
        try {
            couponService.receive(100L, 99L);
        } catch (BizException ex) {
            assertEquals(AppError.COUPON_TEMPLATE_NOT_FOUND, ex.getErrorCode());
            return;
        }
        fail("expected BizException");
    }

    @Test
    public void should_skipCoupon_when_thresholdIsNullInListUsable() {
        UserCoupon coupon = new UserCoupon();
        coupon.setId(2L);
        coupon.setUserId(100L);
        coupon.setTemplateId(10L);
        coupon.setThreshold(null);
        coupon.setStatus(0);
        CouponTemplate template = new CouponTemplate();
        template.setId(10L);
        template.setStatus(1);
        when(iUserCouponService.list(any(Wrapper.class))).thenReturn(java.util.Collections.singletonList(coupon));
        when(iCouponTemplateService.getById(10L)).thenReturn(template);

        assertTrue(couponService.listUsable(100L, new BigDecimal("100")).isEmpty());
    }

    @Test
    public void should_throwNotAvailable_when_validateThresholdIsNull() {
        availableCoupon.setThreshold(null);
        when(iUserCouponService.getById(1L)).thenReturn(availableCoupon);
        CouponTemplate template = new CouponTemplate();
        template.setId(10L);
        template.setStatus(1);
        when(iCouponTemplateService.getById(10L)).thenReturn(template);
        try {
            couponService.validateForOrder(100L, 1L, new BigDecimal("100"));
        } catch (BizException ex) {
            assertEquals(AppError.COUPON_THRESHOLD_NOT_MET, ex.getErrorCode());
            return;
        }
        fail("expected BizException");
    }
}
