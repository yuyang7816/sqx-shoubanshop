package com.sqx.app.mall.order.service;

import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.bo.MallOrderIdBo;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.mall.order.domain.vo.MallOrderLogisticsVo;
import com.sqx.app.mall.order.enums.MallOrderStatus;
import com.sqx.app.mall.order.service.impl.MallOrderLogisticsServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.system.db.mapper.SysConfigDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MallOrderLogisticsServiceImplTest extends BaseUnitTest {

    @InjectMocks
    private MallOrderLogisticsServiceImpl mallOrderLogisticsService;

    @Mock
    private IMallOrderService iMallOrderService;
    @Mock
    private SysConfigDao sysConfigDao;

    @Test
    public void should_use_mock_tracks_and_transport_status_when_shipped() {
        MallOrder order = buildExpressOrder(MallOrderStatus.SHIPPED.getCode());
        when(iMallOrderService.getById(1L)).thenReturn(order);
        when(sysConfigDao.selectOne(any())).thenReturn(null);

        MallOrderIdBo bo = new MallOrderIdBo();
        bo.setId(1L);
        MallOrderLogisticsVo vo = mallOrderLogisticsService.queryForAdmin(bo);

        assertNotNull(vo);
        assertFalse(vo.getSigned());
        assertEquals("运输中", vo.getStatusText());
        assertNotNull(vo.getTracks());
        assertTrue(vo.getTracks().size() >= 3);
        assertTrue(vo.getTracks().stream().noneMatch(item -> item.getContent().contains("已签收")));
    }

    @Test
    public void should_use_mock_tracks_and_signed_status_when_completed() {
        MallOrder order = buildExpressOrder(MallOrderStatus.COMPLETED.getCode());
        order.setFinishTime(LocalDateTime.of(2026, 8, 10, 12, 0, 0));
        when(iMallOrderService.getById(1L)).thenReturn(order);
        when(sysConfigDao.selectOne(any())).thenReturn(null);

        MallOrderIdBo bo = new MallOrderIdBo();
        bo.setId(1L);
        MallOrderLogisticsVo vo = mallOrderLogisticsService.queryForAdmin(bo);

        assertNotNull(vo);
        assertTrue(vo.getSigned());
        assertEquals("已签收", vo.getStatusText());
        assertTrue(vo.getTracks().stream().anyMatch(item -> item.getContent().contains("已签收")));
    }

    private MallOrder buildExpressOrder(int status) {
        MallOrder order = new MallOrder();
        order.setId(1L);
        order.setUserId(100L);
        order.setOrderNo("M202608100001");
        order.setDeliveryType(1);
        order.setExpressCompany("顺丰速运");
        order.setExpressNo("SF1234567890");
        order.setStatus(status);
        order.setShipTime(LocalDateTime.of(2026, 8, 9, 10, 0, 0));
        return order;
    }
}
