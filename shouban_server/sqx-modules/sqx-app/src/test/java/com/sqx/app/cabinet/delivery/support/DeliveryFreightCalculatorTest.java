package com.sqx.app.cabinet.delivery.support;

import com.sqx.app.support.BaseUnitTest;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;

public class DeliveryFreightCalculatorTest extends BaseUnitTest {

    @Test
    public void should_freeShipping_when_itemCountGe6() {
        BigDecimal freight = DeliveryFreightCalculator.calcFreight(6, new BigDecimal("10"), 6);
        assertEquals(BigDecimal.ZERO, freight);
    }

    @Test
    public void should_chargeBaseFreight_when_itemCountLt6() {
        BigDecimal freight = DeliveryFreightCalculator.calcFreight(5, new BigDecimal("10"), 6);
        assertEquals(new BigDecimal("10"), freight);
    }

    @Test
    public void should_returnZero_when_itemCountZero() {
        BigDecimal freight = DeliveryFreightCalculator.calcFreight(0, new BigDecimal("10"), 6);
        assertEquals(BigDecimal.ZERO, freight);
    }

    @Test
    public void should_useDefaultBase_when_baseFreightNull() {
        BigDecimal freight = DeliveryFreightCalculator.calcFreight(3, null, 6);
        assertEquals(DeliveryFreightCalculator.DEFAULT_FREIGHT_BASE, freight);
    }

    @Test
    public void should_charge_when_oneItemSelected() {
        BigDecimal freight = DeliveryFreightCalculator.calcFreight(1, new BigDecimal("10"), 6);
        assertEquals(new BigDecimal("10"), freight);
    }

    @Test
    public void should_free_when_itemCountEqualsFreeCount() {
        BigDecimal freight = DeliveryFreightCalculator.calcFreight(6, new BigDecimal("15"), 6);
        assertEquals(BigDecimal.ZERO, freight);
    }

    @Test
    public void should_charge_when_oneBelowFreeCount() {
        BigDecimal freight = DeliveryFreightCalculator.calcFreight(5, new BigDecimal("15"), 6);
        assertEquals(new BigDecimal("15"), freight);
    }

    @Test
    public void should_useCustomBaseFreight_when_configured() {
        BigDecimal freight = DeliveryFreightCalculator.calcFreight(2, new BigDecimal("8.50"), 6);
        assertEquals(new BigDecimal("8.50"), freight);
    }

    @Test
    public void should_free_when_freeCountIsOne() {
        BigDecimal freight = DeliveryFreightCalculator.calcFreight(1, new BigDecimal("10"), 1);
        assertEquals(BigDecimal.ZERO, freight);
    }
}
