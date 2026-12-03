package com.sqx.app.base.pay.enums;

import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class BusinessTypeTest extends BaseUnitTest {

    @Test
    public void should_resolveMallOrder_when_codeIsMallOrder() {
        BusinessType type = BusinessType.fromCode("mall_order");
        assertEquals(BusinessType.MALL_ORDER, type);
        assertEquals("商城订单", type.getDesc());
    }

    @Test
    public void should_resolveDrawOrder_when_codeIsDrawOrder() {
        BusinessType type = BusinessType.fromCode("draw_order");
        assertEquals(BusinessType.DRAW_ORDER, type);
        assertEquals("抽奖订单", type.getDesc());
    }

    @Test
    public void should_resolveDeliveryFreight_when_codeIsDeliveryFreight() {
        BusinessType type = BusinessType.fromCode("delivery_freight");
        assertEquals(BusinessType.DELIVERY_FREIGHT, type);
        assertEquals("赏袋发货运费", type.getDesc());
    }

    @Test
    public void should_resolveWalletRecharge_when_codeIsWalletRecharge() {
        BusinessType type = BusinessType.fromCode("wallet_recharge");
        assertEquals(BusinessType.WALLET_RECHARGE, type);
        assertEquals("余额充值", type.getDesc());
    }

    @Test
    public void should_haveUniqueCodes() {
        java.util.Set<String> codes = new java.util.HashSet<>();
        for (BusinessType type : BusinessType.values()) {
            assertTrue("重复业务类型 code: " + type.name(), codes.add(type.getCode()));
        }
    }

    @Test
    public void should_throwBizException_when_codeIsUnknown() {
        try {
            BusinessType.fromCode("unknown_biz");
            fail("expected BizException");
        } catch (BizException ex) {
            assertEquals("不支持的业务类型", ex.getMessage());
        }
    }
}
