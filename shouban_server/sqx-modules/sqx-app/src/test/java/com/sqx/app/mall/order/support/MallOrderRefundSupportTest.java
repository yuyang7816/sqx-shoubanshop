package com.sqx.app.mall.order.support;

import com.sqx.app.coupon.service.CouponService;
import com.sqx.app.mall.goods.db.service.IMallGoodsService;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.mall.order.enums.MallOrderStatus;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.pay.domain.RefundRequest;
import com.sqx.common.pay.service.IPayService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MallOrderRefundSupportTest extends BaseUnitTest {

    @InjectMocks
    private MallOrderRefundSupport mallOrderRefundSupport;

    @Mock
    private IUserWalletService iUserWalletService;
    @Mock
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Mock
    private IMallGoodsService iMallGoodsService;
    @Mock
    private CouponService couponService;
    @Mock
    private IPayService iPayService;
    @Mock
    private MallOrderPlusCoinFreightSupport mallOrderPlusCoinFreightSupport;

    private MallOrder order;

    @Before
    public void setUp() {
        order = new MallOrder();
        order.setId(1L);
        order.setOrderNo("202607161300001");
        order.setUserId(100L);
        order.setGoodsId(10L);
        order.setQuantity(1);
        order.setPayAmount(new BigDecimal("99"));
        order.setStatus(MallOrderStatus.WAIT_SHIP.getCode());
    }

    @Test
    public void should_detectPaidOrder_when_waitShipWithoutPayTime() {
        assertTrue(mallOrderRefundSupport.isPaidOrder(order));
    }

    @Test
    public void should_detectPaidOrder_when_waitPayWithTransactionId() {
        order.setStatus(MallOrderStatus.WAIT_PAY.getCode());
        order.setTransactionId("wx-tx-001");
        assertTrue(mallOrderRefundSupport.isPaidOrder(order));
    }

    @Test
    public void should_notDetectPaidOrder_when_waitPayWithoutPayInfo() {
        order.setStatus(MallOrderStatus.WAIT_PAY.getCode());
        assertFalse(mallOrderRefundSupport.isPaidOrder(order));
    }

    @Test
    public void should_refundViaWx_when_payTypeIsWx() throws Exception {
        order.setPayType("wx");
        order.setCouponId(8L);
        when(iUserWalletTransactionService.count(any())).thenReturn(0L);
        when(iUserWalletTransactionService.save(any())).thenReturn(true);
        when(iMallGoodsService.update(any())).thenReturn(true);

        mallOrderRefundSupport.refundPaidOrder(order, "未发货用户取消订单");

        verify(iPayService).refund(any(RefundRequest.class));
        verify(couponService).restore(8L, 1L);
        verify(iUserWalletService, never()).incr(any(), any());
    }

    @Test(expected = BizException.class)
    public void should_throw_when_payTypeUnknown() {
        order.setPayType("mock");
        when(iUserWalletTransactionService.count(any())).thenReturn(0L);
        when(iMallGoodsService.update(any())).thenReturn(true);

        mallOrderRefundSupport.refundPaidOrder(order, "用户取消");
    }

    @Test
    public void should_refundToWallet_when_waitShipWithoutPayTime() throws Exception {
        order.setPayType("balance");
        when(iUserWalletTransactionService.count(any())).thenReturn(0L);
        when(iUserWalletService.getOne(any())).thenReturn(null);
        when(iUserWalletService.save(any())).thenReturn(true);
        when(iUserWalletService.incr(any(), any())).thenReturn(1);
        when(iUserWalletTransactionService.save(any())).thenReturn(true);
        when(iMallGoodsService.update(any())).thenReturn(true);

        mallOrderRefundSupport.refundPaidOrder(order, "未发货用户取消订单");

        verify(iUserWalletService).incr(100L, new BigDecimal("99"));
    }

    @Test
    public void should_skipRefund_when_unpaidWaitPay() {
        order.setStatus(MallOrderStatus.WAIT_PAY.getCode());
        mallOrderRefundSupport.refundPaidOrder(order, "用户取消");
        verify(iUserWalletService, never()).incr(any(), any());
    }
}
