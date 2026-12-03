package com.sqx.app.coin.support;

import com.sqx.app.support.BaseUnitTest;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CashPayAmountSupportTest extends BaseUnitTest {

    @Mock
    private PlusCoinConfigSupport plusCoinConfigSupport;

    @Before
    public void setUp() {
        when(plusCoinConfigSupport.coinsPerYuan()).thenReturn(100);
        when(plusCoinConfigSupport.coinsToYuan(490)).thenReturn(new BigDecimal("4.90"));
        when(plusCoinConfigSupport.coinsToYuan(500)).thenReturn(new BigDecimal("5.00"));
    }

    @Test
    public void should_keepCash_when_partialPlusDeduct() {
        PlusCoinFreightDeductResult result = new PlusCoinFreightDeductResult();
        result.setPlusCoinUsed(200);
        result.setPlusCoinDeduct(new BigDecimal("2.00"));
        result.setCashPayAmount(new BigDecimal("3.00"));

        CashPayAmountSupport.enforceMinOnlinePay(new BigDecimal("5.00"), result, plusCoinConfigSupport);

        assertEquals(new BigDecimal("3.00"), result.getCashPayAmount());
        assertEquals(200, result.getPlusCoinUsed());
    }

    @Test
    public void should_enforceMinCash_when_plusDeductZeroesOut() {
        PlusCoinFreightDeductResult result = new PlusCoinFreightDeductResult();
        result.setPlusCoinUsed(500);
        result.setPlusCoinDeduct(new BigDecimal("5.00"));
        result.setCashPayAmount(BigDecimal.ZERO);

        CashPayAmountSupport.enforceMinOnlinePay(new BigDecimal("5.00"), result, plusCoinConfigSupport);

        assertEquals(CashPayAmountSupport.MIN_ONLINE_PAY_AMOUNT, result.getCashPayAmount());
        assertEquals(490, result.getPlusCoinUsed());
        assertEquals(new BigDecimal("4.90"), result.getPlusCoinDeduct());
    }

    @Test
    public void should_enforceMinCash_when_couponOnlyZeroesOut() {
        PlusCoinFreightDeductResult result = new PlusCoinFreightDeductResult();
        result.setCashPayAmount(BigDecimal.ZERO);

        CashPayAmountSupport.enforceMinOnlinePay(new BigDecimal("5.00"), result, plusCoinConfigSupport);

        assertEquals(CashPayAmountSupport.MIN_ONLINE_PAY_AMOUNT, result.getCashPayAmount());
        assertEquals(0, result.getPlusCoinUsed());
    }

    @Test
    public void should_keepZeroPay_when_welfareMandatoryOnly() {
        PlusCoinDrawDeductResult result = new PlusCoinDrawDeductResult();
        result.setOriginalAmount(new BigDecimal("10.00"));
        result.setMandatoryCoins(1000);
        result.setOptionalCoins(0);
        result.setOptionalDeductAmount(BigDecimal.ZERO);
        result.setTotalCoins(1000);
        result.setPayAmount(BigDecimal.ZERO);

        PlusCoinDrawConfigSupport drawConfig = org.mockito.Mockito.mock(PlusCoinDrawConfigSupport.class);
        CashPayAmountSupport.enforceMinOnlinePayForDraw(result, drawConfig);

        assertEquals(new BigDecimal("0.00"), result.getPayAmount());
    }
}
