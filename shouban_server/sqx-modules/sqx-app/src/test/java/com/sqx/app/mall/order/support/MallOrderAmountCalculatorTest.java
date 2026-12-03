package com.sqx.app.mall.order.support;

import com.sqx.app.coin.support.CashPayAmountSupport;
import com.sqx.app.support.BaseUnitTest;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;

public class MallOrderAmountCalculatorTest extends BaseUnitTest {

    @Test
    public void should_freeShipping_when_goodsAmountGe100() {
        BigDecimal freight = MallOrderAmountCalculator.calcFreight(new BigDecimal("100"));
        assertEquals(new BigDecimal("0.00"), freight);
    }

    @Test
    public void should_chargeBaseFreight_when_goodsAmountLt100() {
        BigDecimal freight = MallOrderAmountCalculator.calcFreight(new BigDecimal("99.99"));
        assertEquals(new BigDecimal("5.00"), freight);
    }

    @Test
    public void should_calcPayAmount_when_couponPartial() {
        BigDecimal payAmount = MallOrderAmountCalculator.calcPayAmount(
                new BigDecimal("99"),
                new BigDecimal("5"),
                new BigDecimal("10"));
        assertEquals(new BigDecimal("94.00"), payAmount);
    }

    @Test
    public void should_freeShipping_when_goodsAmountEqualsThreshold() {
        BigDecimal freight = MallOrderAmountCalculator.calcFreight(new BigDecimal("100.00"));
        assertEquals(new BigDecimal("0.00"), freight);
    }

    @Test(expected = IllegalArgumentException.class)
    public void should_throw_when_goodsAmountNull() {
        MallOrderAmountCalculator.calcPayAmount(null, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    @Test
    public void should_notBelowZero_when_couponExceedsTotal() {
        BigDecimal payAmount = MallOrderAmountCalculator.calcPayAmount(
                new BigDecimal("50"),
                new BigDecimal("5"),
                new BigDecimal("100"));
        assertEquals(CashPayAmountSupport.MIN_ONLINE_PAY_AMOUNT, payAmount);
    }

    @Test
    public void should_calcPayAmount_when_plusCoinDeductApplied() {
        BigDecimal payAmount = MallOrderAmountCalculator.calcPayAmount(
                new BigDecimal("99"),
                new BigDecimal("5"),
                new BigDecimal("10"),
                new BigDecimal("20"));
        assertEquals(new BigDecimal("74.00"), payAmount);
    }

    @Test
    public void should_notBelowZero_when_plusCoinExceedsTotal() {
        BigDecimal payAmount = MallOrderAmountCalculator.calcPayAmount(
                new BigDecimal("50"),
                new BigDecimal("5"),
                BigDecimal.ZERO,
                new BigDecimal("100"));
        assertEquals(CashPayAmountSupport.MIN_ONLINE_PAY_AMOUNT, payAmount);
    }

    @Test
    public void should_enforceMinPay_when_couponAndPlusZeroOut() {
        BigDecimal payAmount = MallOrderAmountCalculator.calcPayAmount(
                new BigDecimal("50"),
                new BigDecimal("5"),
                new BigDecimal("55"),
                BigDecimal.ZERO);
        assertEquals(CashPayAmountSupport.MIN_ONLINE_PAY_AMOUNT, payAmount);
    }

    @Test
    public void should_chargeBaseFreight_when_freeThresholdIsZero() {
        BigDecimal freight = MallOrderAmountCalculator.calcFreight(
                new BigDecimal("299"),
                new BigDecimal("10"),
                BigDecimal.ZERO);
        assertEquals(new BigDecimal("10.00"), freight);
    }
}
