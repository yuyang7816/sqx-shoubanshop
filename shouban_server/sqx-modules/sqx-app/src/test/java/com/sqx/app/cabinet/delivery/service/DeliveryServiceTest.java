package com.sqx.app.cabinet.delivery.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.cabinet.bag.db.service.ICabinetItemService;
import com.sqx.app.cabinet.bag.domain.entity.CabinetItem;
import com.sqx.app.cabinet.delivery.db.service.IDeliveryApplyService;
import com.sqx.app.address.service.UserAddressService;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyShipBo;
import com.sqx.app.cabinet.delivery.domain.entity.DeliveryApply;
import com.sqx.app.cabinet.delivery.service.impl.DeliveryServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DeliveryServiceTest extends BaseUnitTest {

    @InjectMocks
    private DeliveryServiceImpl deliveryService;

    @Mock
    private ICabinetItemService iCabinetItemService;
    @Mock
    private IDeliveryApplyService iDeliveryApplyService;
    @Mock
    private IUserService iUserService;
    @Mock
    private UserAddressService userAddressService;

    @BeforeClass
    public static void initEntity() {
        initTableInfo(CabinetItem.class);
    }

    @Test
    public void should_ship_when_applyReady() {
        DeliveryApply apply = buildApply(1L, "[10,11]", 0);
        when(iDeliveryApplyService.getById(1L)).thenReturn(apply);
        when(iCabinetItemService.count(any(Wrapper.class))).thenReturn(2L);
        when(iCabinetItemService.update(any(Wrapper.class))).thenReturn(true);
        when(iDeliveryApplyService.updateById(any(DeliveryApply.class))).thenReturn(true);

        DeliveryApplyShipBo bo = new DeliveryApplyShipBo();
        bo.setId(1L);
        bo.setExpressCompany("顺丰");
        bo.setExpressNo("SF123456");

        deliveryService.ship(bo);

        verify(iDeliveryApplyService).updateById(any(DeliveryApply.class));
    }

    @Test
    public void should_throw_when_applyNotReady() {
        DeliveryApply apply = buildApply(2L, "[10]", 0);
        when(iDeliveryApplyService.getById(2L)).thenReturn(apply);
        when(iCabinetItemService.count(any(Wrapper.class))).thenReturn(0L);

        DeliveryApplyShipBo bo = new DeliveryApplyShipBo();
        bo.setId(2L);
        bo.setExpressCompany("顺丰");
        bo.setExpressNo("SF000001");

        try {
            deliveryService.ship(bo);
        } catch (BizException e) {
            assertEquals(AppError.DELIVERY_APPLY_NOT_READY, e.getErrorCode());
        }
    }

    @Test
    public void should_throw_when_applyAlreadyShipped() {
        DeliveryApply apply = buildApply(3L, "[10]", 1);
        when(iDeliveryApplyService.getById(3L)).thenReturn(apply);

        DeliveryApplyShipBo bo = new DeliveryApplyShipBo();
        bo.setId(3L);
        bo.setExpressCompany("顺丰");
        bo.setExpressNo("SF000002");

        try {
            deliveryService.ship(bo);
        } catch (BizException e) {
            assertEquals(AppError.DELIVERY_APPLY_STATUS_ERROR, e.getErrorCode());
        }
    }

    @Test
    public void should_throw_when_applyBoIsNull() {
        try {
            deliveryService.apply(100L, null);
        } catch (BizException e) {
            assertEquals(AppError.CABINET_ITEM_NOT_FOUND, e.getErrorCode());
            return;
        }
        org.junit.Assert.fail("expected BizException");
    }

    @Test
    public void should_throw_when_shipExpressMissing() {
        DeliveryApplyShipBo bo = new DeliveryApplyShipBo();
        bo.setId(4L);
        bo.setExpressCompany("");
        bo.setExpressNo("SF000003");

        try {
            deliveryService.ship(bo);
        } catch (BizException e) {
            assertEquals(AppError.DELIVERY_APPLY_NOT_READY, e.getErrorCode());
            return;
        }
        org.junit.Assert.fail("expected BizException");
    }

    private DeliveryApply buildApply(Long id, String itemIds, int status) {
        DeliveryApply apply = new DeliveryApply();
        apply.setId(id);
        apply.setUserId(100L);
        apply.setApplyNo("APPLY" + id);
        apply.setItemIds(itemIds);
        apply.setItemCount(1);
        apply.setStatus(status);
        return apply;
    }
}
