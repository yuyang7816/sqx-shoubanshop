package com.sqx.app.mall.order.service;

import com.sqx.app.address.domain.entity.UserAddress;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.address.service.UserAddressService;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.coupon.service.CouponService;
import com.sqx.app.mall.goods.domain.entity.MallGoods;
import com.sqx.app.mall.goods.service.MallGoodsService;
import com.sqx.app.mall.order.db.service.IMallOrderLogService;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.bo.MallOrderCreateBo;
import com.sqx.app.mall.order.domain.bo.MallOrderIdBo;
import com.sqx.app.mall.order.domain.bo.MallOrderShipBo;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.mall.order.enums.MallOrderStatus;
import com.sqx.app.mall.order.service.impl.MallOrderServiceImpl;
import com.sqx.app.base.pay.business.handler.MallOrderPayHandler;
import com.sqx.app.coin.support.PlusCoinFreightDeductResult;
import com.sqx.app.coin.support.PlusCoinFreightDeductSupport;
import com.sqx.app.coin.support.PlusCoinSpendSupport;
import com.sqx.app.mall.order.support.MallOrderPlusCoinFreightSupport;
import com.sqx.app.mall.order.support.MallOrderRefundSupport;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class MallOrderServiceTest extends BaseUnitTest {

    @InjectMocks
    private MallOrderServiceImpl mallOrderService;

    @Mock
    private IMallOrderService iMallOrderService;
    @Mock
    private IMallOrderLogService iMallOrderLogService;
    @Mock
    private MallGoodsService mallGoodsService;
    @Mock
    private UserAddressService userAddressService;
    @Mock
    private CouponService couponService;
    @Mock
    private IUserService iUserService;
    @Mock
    private MallOrderRefundSupport mallOrderRefundSupport;
    @Mock
    private PlusCoinFreightDeductSupport plusCoinFreightDeductSupport;
    @Mock
    private PlusCoinSpendSupport plusCoinSpendSupport;
    @Mock
    private MallOrderPlusCoinFreightSupport mallOrderPlusCoinFreightSupport;
    @Mock
    private MallOrderPayHandler mallOrderPayHandler;

    @org.junit.Before
    public void setUpPlusCoinDeduct() {
        when(plusCoinFreightDeductSupport.calculate(any(), any(), anyBoolean())).thenAnswer(invocation -> {
            BigDecimal payable = invocation.getArgument(1);
            PlusCoinFreightDeductResult result = new PlusCoinFreightDeductResult();
            result.setCashPayAmount(payable);
            return result;
        });
        when(plusCoinFreightDeductSupport.preview(any(), any())).thenAnswer(invocation -> {
            PlusCoinFreightDeductResult result = new PlusCoinFreightDeductResult();
            result.setCashPayAmount(invocation.getArgument(1));
            return result;
        });
    }

    @Test(expected = BizException.class)
    public void should_throw_when_stockNotEnough() {
        MallGoods goods = buildGoods(10);
        goods.setStock(0);
        when(mallGoodsService.getOnShelfGoods(1L)).thenReturn(goods);

        MallOrderCreateBo bo = new MallOrderCreateBo();
        bo.setGoodsId(1L);
        bo.setQuantity(1);
        bo.setDeliveryType(2);
        mallOrderService.create(100L, bo);
    }

    @Test
    public void should_createOrder_when_deliveryToCabinet() {
        MallGoods goods = buildGoods(10);
        when(mallGoodsService.getOnShelfGoods(1L)).thenReturn(goods);
        when(couponService.validateForOrder(any(), any(), any())).thenReturn(null);
        when(iMallOrderService.save(any(MallOrder.class))).thenAnswer(invocation -> {
            MallOrder order = invocation.getArgument(0);
            order.setId(99L);
            return true;
        });

        MallOrderCreateBo bo = new MallOrderCreateBo();
        bo.setGoodsId(1L);
        bo.setQuantity(1);
        bo.setDeliveryType(2);

        assertNotNull(mallOrderService.create(100L, bo).getOrderNo());
        verify(iMallOrderService).save(any(MallOrder.class));
    }

    @Test(expected = BizException.class)
    public void should_throw_when_expressWithoutAddress() {
        MallGoods goods = buildGoods(10);
        when(mallGoodsService.getOnShelfGoods(1L)).thenReturn(goods);
        when(couponService.validateForOrder(any(), any(), any())).thenReturn(null);

        MallOrderCreateBo bo = new MallOrderCreateBo();
        bo.setGoodsId(1L);
        bo.setQuantity(1);
        bo.setDeliveryType(1);
        mallOrderService.create(100L, bo);
    }

    @Test
    public void should_cancel_when_waitPay() {
        MallOrder order = new MallOrder();
        order.setId(1L);
        order.setUserId(100L);
        order.setStatus(MallOrderStatus.WAIT_PAY.getCode());
        when(iMallOrderService.getById(1L)).thenReturn(order);
        when(iMallOrderService.updateById(any(MallOrder.class))).thenReturn(true);
        when(iMallOrderLogService.save(any())).thenReturn(true);

        MallOrderIdBo bo = new MallOrderIdBo();
        bo.setId(1L);
        mallOrderService.cancel(100L, bo);

        assertEquals(MallOrderStatus.CANCELLED.getCode(), order.getStatus().intValue());
    }

    @Test
    public void should_refund_when_cancelPaidWaitPay() {
        MallOrder order = new MallOrder();
        order.setId(1L);
        order.setUserId(100L);
        order.setStatus(MallOrderStatus.WAIT_PAY.getCode());
        order.setTransactionId("wx-tx-001");
        order.setPayAmount(new BigDecimal("99"));
        when(iMallOrderService.getById(1L)).thenReturn(order);
        when(iMallOrderService.updateById(any(MallOrder.class))).thenReturn(true);
        when(iMallOrderLogService.save(any())).thenReturn(true);
        when(mallOrderRefundSupport.isPaidOrder(order)).thenReturn(true);

        MallOrderIdBo bo = new MallOrderIdBo();
        bo.setId(1L);
        mallOrderService.cancel(100L, bo);

        verify(mallOrderRefundSupport).refundPaidOrder(order, "用户取消已支付订单");
        assertEquals(MallOrderStatus.REFUNDED.getCode(), order.getStatus().intValue());
    }

    @Test
    public void should_refund_when_cancelWaitShip() {
        MallOrder order = new MallOrder();
        order.setId(1L);
        order.setUserId(100L);
        order.setStatus(MallOrderStatus.WAIT_SHIP.getCode());
        when(iMallOrderService.getById(1L)).thenReturn(order);
        when(iMallOrderService.updateById(any(MallOrder.class))).thenReturn(true);
        when(iMallOrderLogService.save(any())).thenReturn(true);

        MallOrderIdBo bo = new MallOrderIdBo();
        bo.setId(1L);
        mallOrderService.cancel(100L, bo);

        verify(mallOrderRefundSupport).refundPaidOrder(order, "未发货用户取消订单");
        assertEquals(MallOrderStatus.REFUNDED.getCode(), order.getStatus().intValue());
    }

    @Test(expected = BizException.class)
    public void should_throw_when_cancelShippedOrder() {
        MallOrder order = new MallOrder();
        order.setId(1L);
        order.setUserId(100L);
        order.setStatus(MallOrderStatus.SHIPPED.getCode());
        when(iMallOrderService.getById(1L)).thenReturn(order);

        MallOrderIdBo bo = new MallOrderIdBo();
        bo.setId(1L);
        mallOrderService.cancel(100L, bo);
    }

    @Test
    public void should_ship_when_waitShipExpressOrder() {
        MallOrder order = new MallOrder();
        order.setId(1L);
        order.setOrderNo("202607181200001");
        order.setDeliveryType(1);
        order.setStatus(MallOrderStatus.WAIT_SHIP.getCode());
        when(iMallOrderService.getById(1L)).thenReturn(order);
        when(iMallOrderService.updateById(any(MallOrder.class))).thenReturn(true);
        when(iMallOrderLogService.save(any())).thenReturn(true);

        MallOrderShipBo bo = new MallOrderShipBo();
        bo.setId(1L);
        bo.setExpressCompany("顺丰速运");
        bo.setExpressNo("SF1234567890");
        mallOrderService.ship(bo);

        assertEquals(MallOrderStatus.SHIPPED.getCode(), order.getStatus().intValue());
        assertEquals("顺丰速运", order.getExpressCompany());
        assertEquals("SF1234567890", order.getExpressNo());
        assertNotNull(order.getShipTime());
    }

    @Test(expected = BizException.class)
    public void should_throw_when_shipNonWaitShip() {
        MallOrder order = new MallOrder();
        order.setId(1L);
        order.setDeliveryType(1);
        order.setStatus(MallOrderStatus.WAIT_PAY.getCode());
        when(iMallOrderService.getById(1L)).thenReturn(order);

        MallOrderShipBo bo = new MallOrderShipBo();
        bo.setId(1L);
        bo.setExpressCompany("顺丰速运");
        bo.setExpressNo("SF1234567890");
        mallOrderService.ship(bo);
    }

    @Test(expected = BizException.class)
    public void should_throw_when_shipCabinetOrder() {
        MallOrder order = new MallOrder();
        order.setId(1L);
        order.setDeliveryType(2);
        order.setStatus(MallOrderStatus.WAIT_SHIP.getCode());
        when(iMallOrderService.getById(1L)).thenReturn(order);

        MallOrderShipBo bo = new MallOrderShipBo();
        bo.setId(1L);
        bo.setExpressCompany("顺丰速运");
        bo.setExpressNo("SF1234567890");
        mallOrderService.ship(bo);
    }

    private MallGoods buildGoods(int stock) {
        MallGoods goods = new MallGoods();
        goods.setId(1L);
        goods.setName("测试商品");
        goods.setImageUrl("img.png");
        goods.setPrice(new BigDecimal("99"));
        goods.setStock(stock);
        goods.setStatus(1);
        return goods;
    }
}
