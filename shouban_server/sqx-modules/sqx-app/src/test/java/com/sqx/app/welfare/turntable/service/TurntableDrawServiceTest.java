package com.sqx.app.welfare.turntable.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.app.welfare.turntable.db.service.IWelfareTurntablePrizeService;
import com.sqx.app.welfare.turntable.domain.entity.WelfareTurntablePrize;
import com.sqx.app.welfare.turntable.domain.vo.TurntableDrawResultVo;
import com.sqx.app.welfare.turntable.domain.vo.TurntablePrizeVo;
import com.sqx.app.welfare.turntable.service.impl.TurntableServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class TurntableDrawServiceTest extends BaseUnitTest {

    @InjectMocks
    private TurntableServiceImpl turntableService;

    @Mock
    private IWelfareTurntablePrizeService iWelfareTurntablePrizeService;
    @Mock
    private WelfareRewardGranter welfareRewardGranter;

    @BeforeClass
    public static void initEntity() {
        initTableInfo(WelfareTurntablePrize.class);
    }

    @Test
    public void should_listPrizes_when_configured() {
        WelfareTurntablePrize prize = buildPrize(1L, "PLUS币*88", 1, "88");
        when(iWelfareTurntablePrizeService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(prize));

        List<TurntablePrizeVo> prizes = turntableService.prizes(1);

        assertEquals(1, prizes.size());
        assertEquals("PLUS币*88", prizes.get(0).getName());
    }

    @Test
    public void should_returnEmptyPrizes_when_notConfigured() {
        when(iWelfareTurntablePrizeService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());
        assertTrue(turntableService.prizes(1).isEmpty());
    }

    @Test
    public void should_returnChance_when_userHasChance() {
        when(welfareRewardGranter.getTurntableChance(100L, 1)).thenReturn(3L);
        Map<String, Long> chance = turntableService.chance(100L, 1);
        assertEquals(Long.valueOf(3L), chance.get("chance"));
    }

    @Test
    public void should_returnZeroChance_when_userHasNone() {
        when(welfareRewardGranter.getTurntableChance(100L, 1)).thenReturn(0L);
        Map<String, Long> chance = turntableService.chance(100L, 1);
        assertEquals(Long.valueOf(0L), chance.get("chance"));
    }

    @Test
    public void should_drawPrize_when_hasChance() {
        when(welfareRewardGranter.consumeTurntableChance(100L, 1)).thenReturn(true);
        when(welfareRewardGranter.getTurntableChance(100L, 1)).thenReturn(2L);
        WelfareTurntablePrize prize = buildPrize(1L, "PLUS币*88", 1, "88");
        prize.setProbability(new BigDecimal("1"));
        when(iWelfareTurntablePrizeService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(prize));

        TurntableDrawResultVo result = turntableService.draw(100L, 1);
        assertNotNull(result);
        assertNotNull(result.getPrize());
        assertEquals(Long.valueOf(2L), result.getRemainingChance());
        verify(welfareRewardGranter).grantPlusCoin(eq(100L), any(BigDecimal.class),
                eq(WelfareRewardGranter.BIZ_TURNTABLE), eq(1L), anyString());
    }

    @Test
    public void should_grantCoupon_when_couponPrizeDrawn() {
        when(welfareRewardGranter.consumeTurntableChance(100L, 1)).thenReturn(true);
        WelfareTurntablePrize prize = buildPrize(2L, "优惠券5元", 2, "999001");
        prize.setProbability(new BigDecimal("1"));
        when(iWelfareTurntablePrizeService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(prize));

        turntableService.draw(100L, 1);

        verify(welfareRewardGranter).grant(eq(100L), eq(WelfareRewardGranter.REWARD_COUPON), eq("999001"),
                eq(WelfareRewardGranter.BIZ_TURNTABLE), eq(2L), anyString());
        verify(welfareRewardGranter, never()).grantPlusCoin(anyLong(), any(), anyInt(), anyLong(), anyString());
    }

    @Test(expected = BizException.class)
    public void should_rejectDraw_when_noChance() {
        WelfareTurntablePrize prize = buildPrize(1L, "PLUS币*88", 1, "88");
        when(iWelfareTurntablePrizeService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(prize));
        when(welfareRewardGranter.consumeTurntableChance(100L, 1)).thenReturn(false);
        try {
            turntableService.draw(100L, 1);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_TURNTABLE_NO_CHANCE.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectDraw_when_prizePoolEmpty() {
        when(iWelfareTurntablePrizeService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());
        try {
            turntableService.draw(100L, 1);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_TURNTABLE_PRIZE_EMPTY.getCode(), e.getErrorCode().getCode());
            verify(welfareRewardGranter, never()).consumeTurntableChance(anyLong(), anyInt());
            throw e;
        }
    }

    private WelfareTurntablePrize buildPrize(Long id, String name, int prizeType, String prizeValue) {
        WelfareTurntablePrize prize = new WelfareTurntablePrize();
        prize.setId(id);
        prize.setName(name);
        prize.setPrizeType(prizeType);
        prize.setPrizeValue(prizeValue);
        return prize;
    }
}
