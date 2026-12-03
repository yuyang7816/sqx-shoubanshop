package com.sqx.app.mall.order.refund.service;

import com.sqx.app.mall.order.db.service.IMallOrderLogService;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.mall.order.enums.MallOrderStatus;
import com.sqx.app.mall.order.refund.db.service.IMallRefundService;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundApplyBo;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundAuditBo;
import com.sqx.app.mall.order.refund.domain.entity.MallRefund;
import com.sqx.app.mall.order.refund.domain.vo.MallRefundVo;
import com.sqx.app.mall.order.refund.enums.MallRefundStatus;
import com.sqx.app.mall.order.refund.service.impl.MallRefundServiceImpl;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MallRefundServiceTest extends BaseUnitTest {

    @InjectMocks
    private MallRefundServiceImpl mallRefundService;

    @Mock
    private IMallRefundService iMallRefundService;
    @Mock
    private IMallOrderService iMallOrderService;
    @Mock
    private IMallOrderLogService iMallOrderLogService;
    @Mock
    private MallOrderRefundSupport mallOrderRefundSupport;

    @Test(expected = BizException.class)
    public void should_throw_when_orderWaitShip() {
        MallOrder order = buildOrder(MallOrderStatus.WAIT_SHIP.getCode());
        when(iMallOrderService.getById(1L)).thenReturn(order);

        MallRefundApplyBo bo = new MallRefundApplyBo();
        bo.setOrderId(1L);
        bo.setReason("不想要了");
        mallRefundService.apply(100L, bo);
    }

    @Test(expected = BizException.class)
    public void should_throw_when_orderCompleted() {
        MallOrder order = buildOrder(MallOrderStatus.COMPLETED.getCode());
        when(iMallOrderService.getById(1L)).thenReturn(order);

        MallRefundApplyBo bo = new MallRefundApplyBo();
        bo.setOrderId(1L);
        bo.setReason("质量问题");
        mallRefundService.apply(100L, bo);
    }

    @Test
    public void should_applyRefund_when_orderShipped() {
        MallOrder order = buildOrder(MallOrderStatus.SHIPPED.getCode());
        when(iMallOrderService.getById(1L)).thenReturn(order);
        when(iMallRefundService.count(any())).thenReturn(0L);
        when(iMallRefundService.save(any(MallRefund.class))).thenAnswer(invocation -> {
            MallRefund refund = invocation.getArgument(0);
            refund.setId(10L);
            return true;
        });
        when(iMallOrderService.updateById(any(MallOrder.class))).thenReturn(true);
        when(iMallOrderLogService.save(any())).thenReturn(true);

        MallRefundApplyBo bo = new MallRefundApplyBo();
        bo.setOrderId(1L);
        bo.setReason("质量问题");

        MallRefundVo vo = mallRefundService.apply(100L, bo);
        assertEquals(Integer.valueOf(MallRefundStatus.PENDING.getCode()), vo.getStatus());
        verify(iMallRefundService).save(any(MallRefund.class));
        verify(iMallOrderService).updateById(any(MallOrder.class));
        assertEquals(Integer.valueOf(MallOrderStatus.AFTER_SALE.getCode()), order.getStatus());
    }

    @Test(expected = BizException.class)
    public void should_throw_when_orderWaitPay() {
        MallOrder order = buildOrder(MallOrderStatus.WAIT_PAY.getCode());
        when(iMallOrderService.getById(1L)).thenReturn(order);

        MallRefundApplyBo bo = new MallRefundApplyBo();
        bo.setOrderId(1L);
        bo.setReason("不想要了");
        mallRefundService.apply(100L, bo);
    }

    @Test
    public void should_refundOrder_when_auditPass() {
        MallRefund refund = new MallRefund();
        refund.setId(10L);
        refund.setOrderId(1L);
        refund.setStatus(MallRefundStatus.PENDING.getCode());
        refund.setOrderStatusBefore(MallOrderStatus.SHIPPED.getCode());

        MallOrder order = buildOrder(MallOrderStatus.AFTER_SALE.getCode());
        when(iMallRefundService.getById(10L)).thenReturn(refund);
        when(iMallOrderService.getById(1L)).thenReturn(order);
        when(iMallRefundService.updateById(any(MallRefund.class))).thenReturn(true);
        when(iMallOrderService.updateById(any(MallOrder.class))).thenReturn(true);
        when(iMallOrderLogService.save(any())).thenReturn(true);

        MallRefundAuditBo bo = new MallRefundAuditBo();
        bo.setId(10L);
        bo.setPass(true);
        bo.setAuditRemark("同意退款");

        mallRefundService.audit(bo);

        assertEquals(Integer.valueOf(MallRefundStatus.REFUNDED.getCode()), refund.getStatus());
        assertEquals(Integer.valueOf(MallOrderStatus.REFUNDED.getCode()), order.getStatus());
        verify(mallOrderRefundSupport).refundPaidOrder(eq(order), eq("管理端同意售后退款（请自行联系快递拦截包裹）"));
    }

    @Test
    public void should_restoreShippedStatus_when_auditReject() {
        MallRefund refund = new MallRefund();
        refund.setId(10L);
        refund.setOrderId(1L);
        refund.setStatus(MallRefundStatus.PENDING.getCode());
        refund.setOrderStatusBefore(MallOrderStatus.SHIPPED.getCode());

        MallOrder order = buildOrder(MallOrderStatus.AFTER_SALE.getCode());
        when(iMallRefundService.getById(10L)).thenReturn(refund);
        when(iMallOrderService.getById(1L)).thenReturn(order);
        when(iMallRefundService.updateById(any(MallRefund.class))).thenReturn(true);
        when(iMallOrderService.updateById(any(MallOrder.class))).thenReturn(true);
        when(iMallOrderLogService.save(any())).thenReturn(true);

        MallRefundAuditBo bo = new MallRefundAuditBo();
        bo.setId(10L);
        bo.setPass(false);
        bo.setAuditRemark("商品无质量问题");

        mallRefundService.audit(bo);

        assertEquals(Integer.valueOf(MallRefundStatus.REJECTED.getCode()), refund.getStatus());
        assertEquals(Integer.valueOf(MallOrderStatus.SHIPPED.getCode()), order.getStatus());
    }

    @Test(expected = BizException.class)
    public void should_throw_when_refundAlreadyAudited() {
        MallRefund refund = new MallRefund();
        refund.setId(10L);
        refund.setStatus(MallRefundStatus.REFUNDED.getCode());
        when(iMallRefundService.getById(10L)).thenReturn(refund);

        MallRefundAuditBo bo = new MallRefundAuditBo();
        bo.setId(10L);
        bo.setPass(true);
        mallRefundService.audit(bo);
    }

    private MallOrder buildOrder(int status) {
        MallOrder order = new MallOrder();
        order.setId(1L);
        order.setOrderNo("202607211200001");
        order.setUserId(100L);
        order.setGoodsName("测试商品");
        order.setPayAmount(new BigDecimal("99.00"));
        order.setStatus(status);
        return order;
    }
}
