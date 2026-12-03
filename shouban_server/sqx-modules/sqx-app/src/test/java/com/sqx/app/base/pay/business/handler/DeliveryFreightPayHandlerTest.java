package com.sqx.app.base.pay.business.handler;

import com.sqx.app.cabinet.delivery.db.service.IDeliveryApplyService;
import com.sqx.app.cabinet.delivery.domain.entity.DeliveryApply;
import com.sqx.app.cabinet.delivery.service.impl.DeliveryServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class DeliveryFreightPayHandlerTest extends BaseUnitTest {

    @InjectMocks
    private DeliveryFreightPayHandler deliveryFreightPayHandler;

    @Mock
    private IDeliveryApplyService iDeliveryApplyService;
    @Mock
    private DeliveryServiceImpl deliveryService;

    @Test
    public void should_confirmFreightPaid_when_paymentSuccess() {
        DeliveryApply apply = new DeliveryApply();
        apply.setApplyNo("APPLY001");
        apply.setFreightAmount(new BigDecimal("10"));
        when(iDeliveryApplyService.getByApplyNo("APPLY001")).thenReturn(apply);

        deliveryFreightPayHandler.onPaymentSuccess("mock", "APPLY001", "tx1");

        verify(deliveryService).confirmFreightPaid("APPLY001");
    }

    @Test
    public void should_idempotentSkip_when_applyNotFound() {
        when(iDeliveryApplyService.getByApplyNo("UNKNOWN")).thenReturn(null);
        deliveryFreightPayHandler.onPaymentSuccess("mock", "UNKNOWN", "tx1");
        verify(deliveryService, never()).confirmFreightPaid(anyString());
    }
}
