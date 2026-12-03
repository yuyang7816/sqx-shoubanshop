package com.sqx.app.base.pay.business.handler;

import com.sqx.app.prize.draw.db.service.IDrawOrderService;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;
import com.sqx.app.prize.draw.enums.DrawOrderStatus;
import com.sqx.app.prize.draw.service.DrawExecutionService;
import com.sqx.app.support.BaseUnitTest;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class DrawOrderPayHandlerTest extends BaseUnitTest {

    @InjectMocks
    private DrawOrderPayHandler drawOrderPayHandler;

    @Mock
    private IDrawOrderService iDrawOrderService;
    @Mock
    private DrawExecutionService drawExecutionService;

    private DrawOrder waitPayOrder;

    @Before
    public void setUp() {
        waitPayOrder = new DrawOrder();
        waitPayOrder.setId(1L);
        waitPayOrder.setOrderNo("202607161400001");
        waitPayOrder.setUserId(100L);
        waitPayOrder.setPayAmount(new BigDecimal("19.90"));
        waitPayOrder.setStatus(DrawOrderStatus.WAIT_PAY.getCode());
    }

    @Test
    public void should_support_when_orderExists() {
        when(iDrawOrderService.getByOrderNo("202607161400001")).thenReturn(waitPayOrder);
        assertTrue(drawOrderPayHandler.supports("202607161400001"));
    }

    @Test
    public void should_skip_when_alreadyDrawn() {
        waitPayOrder.setStatus(DrawOrderStatus.DRAWN.getCode());
        when(iDrawOrderService.getByOrderNo("202607161400001")).thenReturn(waitPayOrder);

        drawOrderPayHandler.onPaymentSuccess("mock", "202607161400001", "tx1");

        verify(drawExecutionService, never()).executeDraw(any());
    }

    @Test
    public void should_executeDraw_when_paymentSuccess() {
        when(iDrawOrderService.getByOrderNo("202607161400001")).thenReturn(waitPayOrder);
        when(iDrawOrderService.updateById(any(DrawOrder.class))).thenReturn(true);

        drawOrderPayHandler.onPaymentSuccess("mock", "202607161400001", "tx1");

        verify(drawExecutionService).executeDraw(any(DrawOrder.class));
    }
}
