package com.sqx.app.base.pay.business.handler;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.sqx.app.cabinet.bag.db.service.ICabinetItemService;
import com.sqx.app.coupon.service.CouponService;
import com.sqx.app.mall.goods.db.service.IMallGoodsService;
import com.sqx.app.mall.order.db.service.IMallOrderLogService;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.mall.order.enums.MallOrderStatus;
import com.sqx.app.mall.order.support.MallOrderRefundSupport;
import com.sqx.app.referral.support.InviteRewardTrigger;
import com.sqx.app.referral.user.service.ReferralUserCommissionService;
import com.sqx.app.welfare.support.WelfareTaskTrigger;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.coupon.domain.entity.UserCoupon;
import com.sqx.common.core.exception.BizException;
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
public class MallOrderPayHandlerTest extends BaseUnitTest {

    @InjectMocks
    private MallOrderPayHandler mallOrderPayHandler;

    @Mock
    private IMallOrderService iMallOrderService;
    @Mock
    private IMallOrderLogService iMallOrderLogService;
    @Mock
    private IMallGoodsService iMallGoodsService;
    @Mock
    private ICabinetItemService iCabinetItemService;
    @Mock
    private CouponService couponService;
    @Mock
    private WelfareTaskTrigger welfareTaskTrigger;
    @Mock
    private InviteRewardTrigger inviteRewardTrigger;
    @Mock
    private ReferralUserCommissionService referralUserCommissionService;
    @Mock
    private MallOrderRefundSupport mallOrderRefundSupport;

    private MallOrder waitPayOrder;

    @Before
    public void setUp() {
        waitPayOrder = new MallOrder();
        waitPayOrder.setId(1L);
        waitPayOrder.setOrderNo("202607161300001");
        waitPayOrder.setUserId(100L);
        waitPayOrder.setGoodsId(10L);
        waitPayOrder.setGoodsName("手办");
        waitPayOrder.setGoodsImage("img.png");
        waitPayOrder.setQuantity(1);
        waitPayOrder.setPayAmount(new BigDecimal("99"));
        waitPayOrder.setStatus(MallOrderStatus.WAIT_PAY.getCode());
    }

    @Test
    public void should_support_when_orderExists() {
        when(iMallOrderService.getByOrderNo("202607161300001")).thenReturn(waitPayOrder);
        assertTrue(mallOrderPayHandler.supports("202607161300001"));
    }

    @Test
    public void should_skip_when_alreadyPaid() {
        waitPayOrder.setStatus(MallOrderStatus.WAIT_SHIP.getCode());
        when(iMallOrderService.getByOrderNo("202607161300001")).thenReturn(waitPayOrder);

        mallOrderPayHandler.onPaymentSuccess("wechat", "202607161300001", "tx1");

        verify(iMallOrderService, never()).updateById(any(MallOrder.class));
    }

    @Test
    public void should_waitShip_when_expressDelivery() {
        waitPayOrder.setDeliveryType(1);
        when(iMallOrderService.getByOrderNo("202607161300001")).thenReturn(waitPayOrder);
        when(iMallOrderService.updateById(any(MallOrder.class))).thenReturn(true);
        when(iMallGoodsService.update(any(Wrapper.class))).thenReturn(true);
        when(iMallOrderService.count(any(Wrapper.class))).thenReturn(1L);
        when(iMallOrderLogService.save(any())).thenReturn(true);

        mallOrderPayHandler.onPaymentSuccess("wechat", "202607161300001", "tx1");

        verify(iCabinetItemService, never()).save(any());
        verify(iMallOrderService).updateById(any(MallOrder.class));
    }

    @Test
    public void should_addCabinet_when_deliveryToCabinet() {
        waitPayOrder.setDeliveryType(2);
        when(iMallOrderService.getByOrderNo("202607161300001")).thenReturn(waitPayOrder);
        when(iMallOrderService.updateById(any(MallOrder.class))).thenReturn(true);
        when(iMallGoodsService.update(any(Wrapper.class))).thenReturn(true);
        when(iCabinetItemService.save(any())).thenReturn(true);
        when(iMallOrderService.count(any(Wrapper.class))).thenReturn(1L);
        when(iMallOrderLogService.save(any())).thenReturn(true);

        mallOrderPayHandler.onPaymentSuccess("wechat", "202607161300001", "tx1");

        verify(iCabinetItemService).save(any());
    }

    @Test
    public void should_validateCoupon_when_payWithCoupon() {
        waitPayOrder.setCouponId(5L);
        waitPayOrder.setGoodsAmount(new BigDecimal("100"));
        waitPayOrder.setFreightAmount(new BigDecimal("5"));
        waitPayOrder.setPayAmount(new BigDecimal("85"));
        UserCoupon coupon = new UserCoupon();
        coupon.setId(5L);
        coupon.setAmount(new BigDecimal("20"));
        when(iMallOrderService.getByOrderNo("202607161300001")).thenReturn(waitPayOrder);
        when(couponService.validateForOrder(100L, 5L, new BigDecimal("100"))).thenReturn(coupon);

        BusinessParam param = new BusinessParam();
        param.setOrderNo("202607161300001");
        param.setUserId(100L);
        param.setAmount(new BigDecimal("85"));
        mallOrderPayHandler.validateBeforePay(param);

        verify(couponService).validateForOrder(100L, 5L, new BigDecimal("100"));
    }

    @Test(expected = BizException.class)
    public void should_throw_when_couponUnavailableAtPay() {
        waitPayOrder.setCouponId(5L);
        waitPayOrder.setGoodsAmount(new BigDecimal("100"));
        when(iMallOrderService.getByOrderNo("202607161300001")).thenReturn(waitPayOrder);
        when(couponService.validateForOrder(100L, 5L, new BigDecimal("100")))
                .thenThrow(new BizException("优惠券不可用"));

        BusinessParam param = new BusinessParam();
        param.setOrderNo("202607161300001");
        param.setUserId(100L);
        param.setAmount(new BigDecimal("85"));
        mallOrderPayHandler.validateBeforePay(param);
    }

    @Test
    public void should_redeemCoupon_when_paidWithCoupon() {
        waitPayOrder.setDeliveryType(1);
        waitPayOrder.setCouponId(5L);
        when(iMallOrderService.getByOrderNo("202607161300001")).thenReturn(waitPayOrder);
        when(iMallOrderService.updateById(any(MallOrder.class))).thenReturn(true);
        when(iMallGoodsService.update(any(Wrapper.class))).thenReturn(true);
        when(iMallOrderService.count(any(Wrapper.class))).thenReturn(1L);
        when(iMallOrderLogService.save(any())).thenReturn(true);

        mallOrderPayHandler.onPaymentSuccess("wechat", "202607161300001", "tx1");

        verify(couponService).redeem(5L, 1L);
    }

    @Test
    public void should_refund_when_paymentCallbackAfterCancel() {
        waitPayOrder.setStatus(MallOrderStatus.CANCELLED.getCode());
        when(iMallOrderService.getByOrderNo("202607161300001")).thenReturn(waitPayOrder);
        when(iMallOrderService.updateById(any(MallOrder.class))).thenReturn(true);
        when(iMallOrderLogService.save(any())).thenReturn(true);

        mallOrderPayHandler.onPaymentSuccess("wx", "202607161300001", "tx1");

        verify(mallOrderRefundSupport).refundPaidOrder(waitPayOrder, "支付成功时订单已取消，原路退款");
        verify(iMallGoodsService, never()).update(any(Wrapper.class));
        verify(couponService, never()).redeem(any(), any());
    }
}
