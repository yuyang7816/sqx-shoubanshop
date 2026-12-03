package com.sqx.app.prize.draw.service;

import com.sqx.app.base.enums.AppError;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.sqx.app.prize.draw.db.service.IDrawOrderService;
import com.sqx.app.prize.draw.db.service.IDrawResultService;
import com.sqx.app.prize.draw.domain.bo.DrawConfirmChoiceBo;
import com.sqx.app.prize.draw.domain.bo.DrawOrderCreateBo;
import com.sqx.app.prize.draw.domain.bo.DrawOrderInfoBo;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;
import com.sqx.app.prize.draw.domain.entity.DrawResult;
import com.sqx.app.prize.draw.domain.vo.DrawOrderVo;
import com.sqx.app.prize.draw.enums.DrawOrderStatus;
import com.sqx.app.prize.draw.enums.DrawResultChoice;
import com.sqx.app.prize.draw.enums.DrawType;
import com.sqx.app.base.pay.business.handler.DrawOrderPayHandler;
import com.sqx.app.coin.support.PlusCoinDrawConfigSupport;
import com.sqx.app.coin.support.PlusCoinDrawDeductResult;
import com.sqx.app.coin.support.PlusCoinDrawDeductSupport;
import com.sqx.app.coin.support.PlusCoinSpendSupport;
import com.sqx.app.prize.draw.service.impl.DrawExecutionServiceImpl;
import com.sqx.app.prize.draw.service.impl.DrawOrderServiceImpl;
import com.sqx.app.prize.fan.domain.entity.PrizeFanPack;
import com.sqx.app.prize.fan.service.FanPrizeService;
import com.sqx.app.prize.plus.domain.entity.PrizePlusPack;
import com.sqx.app.prize.plus.service.impl.PlusPrizeServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class DrawOrderServiceTest extends BaseUnitTest {

    @InjectMocks
    private DrawOrderServiceImpl drawOrderService;

    @Mock
    private IDrawOrderService iDrawOrderService;
    @Mock
    private IDrawResultService iDrawResultService;
    @Mock
    private PlusPrizeServiceImpl plusPrizeService;
    @Mock
    private FanPrizeService fanPrizeService;
    @Mock
    private DrawExecutionServiceImpl drawExecutionService;
    @Mock
    private PlusCoinDrawDeductSupport plusCoinDrawDeductSupport;
    @Mock
    private PlusCoinSpendSupport plusCoinSpendSupport;
    @Mock
    private PlusCoinDrawConfigSupport plusCoinDrawConfigSupport;
    @Mock
    private DrawOrderPayHandler drawOrderPayHandler;

    private PrizePlusPack plusPack;
    private PrizeFanPack fanPack;

    @Before
    public void setUp() {
        plusPack = new PrizePlusPack();
        plusPack.setId(1L);
        plusPack.setPriceSingle(new BigDecimal("19.90"));
        plusPack.setPriceFive(new BigDecimal("89.00"));
        plusPack.setPriceTen(new BigDecimal("168.00"));

        fanPack = new PrizeFanPack();
        fanPack.setId(2L);
        fanPack.setPriceSingle(new BigDecimal("29.90"));

        PlusCoinDrawDeductResult deductResult = new PlusCoinDrawDeductResult();
        deductResult.setOriginalAmount(new BigDecimal("19.90"));
        deductResult.setPayAmount(new BigDecimal("19.90"));
        deductResult.setTotalCoins(0);
        deductResult.setOptionalDeductAmount(BigDecimal.ZERO);
        deductResult.setMandatoryCoins(0);
        deductResult.setOptionalCoins(0);
        when(plusCoinDrawDeductSupport.calculate(any(), any(), anyInt(), anyBoolean(), anyBoolean(), anyInt()))
                .thenReturn(deductResult);
        when(plusCoinSpendSupport.readBalance(any())).thenReturn(new BigDecimal("1000"));
    }

    @Test
    public void should_createOrder_when_plusSingleDraw() {
        when(iDrawResultService.count(any())).thenReturn(0L);
        when(plusPrizeService.getOnShelfPack(1L)).thenReturn(plusPack);
        when(iDrawOrderService.save(any(DrawOrder.class))).thenAnswer(invocation -> {
            DrawOrder order = invocation.getArgument(0);
            order.setId(100L);
            return true;
        });

        DrawOrderCreateBo bo = new DrawOrderCreateBo();
        bo.setDrawType(DrawType.PLUS.getCode());
        bo.setPackId(1L);
        bo.setDrawCount(1);

        DrawOrderVo vo = drawOrderService.create(1L, bo);
        assertNotNull(vo.getOrderNo());
        assertEquals(new BigDecimal("19.90"), vo.getPayAmount());
        assertEquals(Integer.valueOf(DrawOrderStatus.WAIT_PAY.getCode()), vo.getStatus());
    }

    @Test
    public void should_allowCreate_when_pendingDuplicateExists() {
        when(iDrawResultService.count(any())).thenReturn(1L);
        when(plusPrizeService.getOnShelfPack(1L)).thenReturn(plusPack);
        when(iDrawOrderService.save(any(DrawOrder.class))).thenAnswer(invocation -> {
            DrawOrder order = invocation.getArgument(0);
            order.setId(102L);
            return true;
        });

        DrawOrderCreateBo bo = new DrawOrderCreateBo();
        bo.setDrawType(DrawType.PLUS.getCode());
        bo.setPackId(1L);
        bo.setDrawCount(1);

        DrawOrderVo vo = drawOrderService.create(1L, bo);
        assertNotNull(vo.getOrderNo());
    }

    @Test(expected = BizException.class)
    public void should_reject_when_invalidDrawCount() {
        when(iDrawResultService.count(any())).thenReturn(0L);
        when(plusPrizeService.getOnShelfPack(1L)).thenReturn(plusPack);

        DrawOrderCreateBo bo = new DrawOrderCreateBo();
        bo.setDrawType(DrawType.PLUS.getCode());
        bo.setPackId(1L);
        bo.setDrawCount(3);

        try {
            drawOrderService.create(1L, bo);
        } catch (BizException e) {
            assertEquals(AppError.INVALID_DRAW_COUNT, e.getErrorCode());
            throw e;
        }
    }

    @Test
    public void should_createOrder_when_plusTenDraw() {
        when(iDrawResultService.count(any())).thenReturn(0L);
        when(plusPrizeService.getOnShelfPack(1L)).thenReturn(plusPack);
        when(iDrawOrderService.save(any(DrawOrder.class))).thenAnswer(invocation -> {
            DrawOrder order = invocation.getArgument(0);
            order.setId(101L);
            return true;
        });

        DrawOrderCreateBo bo = new DrawOrderCreateBo();
        bo.setDrawType(DrawType.PLUS.getCode());
        bo.setPackId(1L);
        bo.setDrawCount(10);

        DrawOrderVo vo = drawOrderService.create(1L, bo);
        assertEquals(new BigDecimal("168.00"), vo.getPayAmount());
        assertEquals(Integer.valueOf(10), vo.getDrawCount());
    }

    @Test
    public void should_createOrder_when_plusFiveDraw() {
        when(iDrawResultService.count(any())).thenReturn(0L);
        when(plusPrizeService.getOnShelfPack(1L)).thenReturn(plusPack);
        when(iDrawOrderService.save(any(DrawOrder.class))).thenReturn(true);

        DrawOrderCreateBo bo = new DrawOrderCreateBo();
        bo.setDrawType(DrawType.PLUS.getCode());
        bo.setPackId(1L);
        bo.setDrawCount(5);

        DrawOrderVo vo = drawOrderService.create(1L, bo);
        assertEquals(new BigDecimal("89.00"), vo.getPayAmount());
        assertEquals(Integer.valueOf(5), vo.getDrawCount());
    }

    @Test(expected = BizException.class)
    public void should_reject_when_invalidDrawType() {
        when(iDrawResultService.count(any())).thenReturn(0L);

        DrawOrderCreateBo bo = new DrawOrderCreateBo();
        bo.setDrawType(99);
        bo.setPackId(1L);
        bo.setDrawCount(1);

        try {
            drawOrderService.create(1L, bo);
        } catch (BizException e) {
            assertEquals("不支持的抽奖类型", e.getMessage());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_reject_when_fanMissingBoxId() {
        when(iDrawResultService.count(any())).thenReturn(0L);

        DrawOrderCreateBo bo = new DrawOrderCreateBo();
        bo.setDrawType(DrawType.FAN.getCode());
        bo.setPackId(2L);
        bo.setDrawCount(1);

        try {
            drawOrderService.create(1L, bo);
        } catch (BizException e) {
            assertEquals("请选择抽奖箱", e.getMessage());
            throw e;
        }
    }

    @Test
    public void should_createOrder_when_fanDraw() {
        when(iDrawResultService.count(any())).thenReturn(0L);
        when(fanPrizeService.getOnShelfPack(2L)).thenReturn(fanPack);
        when(iDrawOrderService.save(any(DrawOrder.class))).thenReturn(true);

        DrawOrderCreateBo bo = new DrawOrderCreateBo();
        bo.setDrawType(DrawType.FAN.getCode());
        bo.setPackId(2L);
        bo.setBoxId(10L);
        bo.setDrawCount(2);

        DrawOrderVo vo = drawOrderService.create(1L, bo);
        assertEquals(new BigDecimal("59.80"), vo.getPayAmount());
        assertEquals(Long.valueOf(10L), vo.getBoxId());
        verify(fanPrizeService).getAvailableBox(10L);
    }

    @Test(expected = BizException.class)
    public void should_rejectResult_when_orderNotDrawn() {
        DrawOrder order = new DrawOrder();
        order.setId(1L);
        order.setUserId(1L);
        order.setStatus(DrawOrderStatus.WAIT_PAY.getCode());
        when(iDrawOrderService.getById(1L)).thenReturn(order);

        DrawOrderInfoBo bo = new DrawOrderInfoBo();
        bo.setId(1L);
        try {
            drawOrderService.result(1L, bo);
        } catch (BizException e) {
            assertEquals(AppError.DRAW_ORDER_STATUS_ERROR, e.getErrorCode());
            throw e;
        }
    }

    @Test
    public void should_returnInfoWithResults_when_orderDrawn() {
        DrawOrder order = new DrawOrder();
        order.setId(1L);
        order.setUserId(1L);
        order.setStatus(DrawOrderStatus.DRAWN.getCode());
        order.setDrawCount(1);
        when(iDrawOrderService.getById(1L)).thenReturn(order);

        DrawResult result = new DrawResult();
        result.setId(11L);
        result.setPrizeName("测试赏品");
        when(iDrawResultService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(result));

        DrawOrderInfoBo bo = new DrawOrderInfoBo();
        bo.setId(1L);
        DrawOrderVo vo = drawOrderService.info(1L, bo);

        assertEquals(Integer.valueOf(DrawOrderStatus.DRAWN.getCode()), vo.getStatus());
        assertEquals(1, vo.getResults().size());
        assertEquals("测试赏品", vo.getResults().get(0).getPrizeName());
    }

    @Test(expected = BizException.class)
    public void should_rejectInfo_when_orderNotOwned() {
        DrawOrder order = new DrawOrder();
        order.setId(1L);
        order.setUserId(2L);
        when(iDrawOrderService.getById(1L)).thenReturn(order);

        DrawOrderInfoBo bo = new DrawOrderInfoBo();
        bo.setId(1L);
        try {
            drawOrderService.info(1L, bo);
        } catch (BizException e) {
            assertEquals(AppError.DRAW_ORDER_NOT_FOUND, e.getErrorCode());
            throw e;
        }
    }

    @Test
    public void should_confirmBuy_when_duplicateResult() {
        DrawResult result = duplicateResult();
        DrawOrder order = drawnOrder(DrawType.PLUS.getCode());
        when(iDrawResultService.getById(10L)).thenReturn(result);
        when(iDrawOrderService.getById(100L)).thenReturn(order);

        DrawConfirmChoiceBo bo = new DrawConfirmChoiceBo();
        bo.setResultId(10L);
        bo.setChoice(DrawResultChoice.BUY.getCode());
        drawOrderService.confirmChoice(1L, bo);

        verify(drawExecutionService).grantToCabinet(eq(order), eq(result));
    }

    @Test
    public void should_confirmSkip_when_duplicateResult() {
        DrawResult result = duplicateResult();
        DrawOrder order = drawnOrder(DrawType.PLUS.getCode());
        when(iDrawResultService.getById(10L)).thenReturn(result);
        when(iDrawOrderService.getById(100L)).thenReturn(order);

        DrawConfirmChoiceBo bo = new DrawConfirmChoiceBo();
        bo.setResultId(10L);
        bo.setChoice(DrawResultChoice.SKIP.getCode());
        drawOrderService.confirmChoice(1L, bo);

        verify(iDrawResultService).updateById(result);
        verify(drawExecutionService).grantToDemonCabinet(eq(1L), eq(result));
        verify(drawExecutionService).saveWinRecord(eq(1L), eq(2), contains("魔王柜"), any());
    }

    @Test(expected = BizException.class)
    public void should_rejectConfirm_when_notDuplicate() {
        DrawResult result = duplicateResult();
        result.setIsDuplicate(0);
        when(iDrawResultService.getById(10L)).thenReturn(result);

        DrawConfirmChoiceBo bo = new DrawConfirmChoiceBo();
        bo.setResultId(10L);
        bo.setChoice(DrawResultChoice.BUY.getCode());
        try {
            drawOrderService.confirmChoice(1L, bo);
        } catch (BizException e) {
            assertEquals(AppError.DRAW_RESULT_NOT_FOUND, e.getErrorCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectConfirm_when_alreadyChosen() {
        DrawResult result = duplicateResult();
        result.setUserChoice(DrawResultChoice.BUY.getCode());
        when(iDrawResultService.getById(10L)).thenReturn(result);

        DrawConfirmChoiceBo bo = new DrawConfirmChoiceBo();
        bo.setResultId(10L);
        bo.setChoice(DrawResultChoice.SKIP.getCode());
        try {
            drawOrderService.confirmChoice(1L, bo);
        } catch (BizException e) {
            assertEquals(AppError.DRAW_RESULT_ALREADY_CHOSEN, e.getErrorCode());
            throw e;
        }
    }

    private DrawResult duplicateResult() {
        DrawResult result = new DrawResult();
        result.setId(10L);
        result.setUserId(1L);
        result.setDrawOrderId(100L);
        result.setIsDuplicate(1);
        result.setUserChoice(DrawResultChoice.PENDING.getCode());
        result.setPrizeName("隐藏款");
        result.setPrizeImage("/img/hidden.png");
        return result;
    }

    private DrawOrder drawnOrder(int drawType) {
        DrawOrder order = new DrawOrder();
        order.setId(100L);
        order.setUserId(1L);
        order.setDrawType(drawType);
        order.setStatus(DrawOrderStatus.DRAWN.getCode());
        return order;
    }
}
