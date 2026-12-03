package com.sqx.app.prize.draw.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.prize.draw.db.service.IDrawResultService;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;
import com.sqx.app.prize.draw.enums.DrawType;
import com.sqx.app.prize.draw.service.impl.DrawExecutionServiceImpl;
import com.sqx.app.prize.plus.db.service.IPrizePlusItemService;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DrawExecutionServiceTest extends BaseUnitTest {

    @InjectMocks
    private DrawExecutionServiceImpl drawExecutionService;

    @Mock
    private IDrawResultService iDrawResultService;
    @Mock
    private IPrizePlusItemService iPrizePlusItemService;

    @BeforeClass
    public static void initEntity() {
        initTableInfo(com.sqx.app.prize.draw.domain.entity.DrawResult.class);
    }

    @Test
    public void should_throwNotFound_when_orderIsNull() {
        try {
            drawExecutionService.executeDraw(null);
        } catch (BizException ex) {
            assertEquals(AppError.DRAW_ORDER_NOT_FOUND, ex.getErrorCode());
            return;
        }
        fail("expected BizException");
    }

    @Test
    public void should_throwStatusError_when_drawTypeUnsupported() {
        DrawOrder order = buildPlusOrder();
        order.setDrawType(99);

        try {
            drawExecutionService.executeDraw(order);
        } catch (BizException ex) {
            assertEquals(AppError.DRAW_ORDER_STATUS_ERROR, ex.getErrorCode());
            return;
        }
        fail("expected BizException");
    }

    @Test
    public void should_throwInvalidCount_when_drawCountMissing() {
        DrawOrder order = buildPlusOrder();
        order.setDrawCount(null);

        try {
            drawExecutionService.executeDraw(order);
        } catch (BizException ex) {
            assertEquals(AppError.INVALID_DRAW_COUNT, ex.getErrorCode());
            return;
        }
        fail("expected BizException");
    }

    @Test
    public void should_throwPackNotFound_when_plusPackIdMissing() {
        DrawOrder order = buildPlusOrder();
        order.setPackId(null);

        try {
            drawExecutionService.executeDraw(order);
        } catch (BizException ex) {
            assertEquals(AppError.PACK_NOT_FOUND, ex.getErrorCode());
            return;
        }
        fail("expected BizException");
    }

    @Test
    public void should_throwStockNotEnough_when_plusPoolEmpty() {
        DrawOrder order = buildPlusOrder();
        when(iDrawResultService.count(any(Wrapper.class))).thenReturn(0L);
        when(iPrizePlusItemService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());

        try {
            drawExecutionService.executeDraw(order);
        } catch (BizException ex) {
            assertEquals(AppError.STOCK_NOT_ENOUGH, ex.getErrorCode());
            return;
        }
        fail("expected BizException");
    }

    private DrawOrder buildPlusOrder() {
        DrawOrder order = new DrawOrder();
        order.setId(1L);
        order.setOrderNo("DRAW001");
        order.setUserId(100L);
        order.setDrawType(DrawType.PLUS.getCode());
        order.setPackId(10L);
        order.setDrawCount(1);
        return order;
    }
}
