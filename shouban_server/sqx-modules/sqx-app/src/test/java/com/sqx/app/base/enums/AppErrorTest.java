package com.sqx.app.base.enums;

import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.domain.Result;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class AppErrorTest extends BaseUnitTest {

    @Test
    public void should_haveUniqueCodes_when_allAppErrorValues() {
        Set<Integer> codes = new HashSet<>();
        for (AppError error : AppError.values()) {
            assertTrue("重复错误码: " + error.name() + " -> " + error.getCode(), codes.add(error.getCode()));
        }
    }

    @Test
    public void should_usePhase0CodeRanges_when_mallCouponDrawCabinet() {
        assertTrue(AppError.GOODS_NOT_FOUND.getCode() >= 10001 && AppError.GOODS_NOT_FOUND.getCode() <= 10099);
        assertTrue(AppError.COUPON_NOT_AVAILABLE.getCode() >= 10101 && AppError.COUPON_NOT_AVAILABLE.getCode() <= 10199);
        assertTrue(AppError.PACK_NOT_FOUND.getCode() >= 10201 && AppError.PACK_NOT_FOUND.getCode() <= 10299);
        assertTrue(AppError.CABINET_ITEM_NOT_FOUND.getCode() >= 10301 && AppError.CABINET_ITEM_NOT_FOUND.getCode() <= 10399);
    }

    @Test
    public void should_returnResultFail_when_useAppErrorCode() {
        Result<String> result = Result.failed(AppError.MALL_ORDER_NOT_FOUND);
        assertEquals(AppError.MALL_ORDER_NOT_FOUND.getCode(), result.getCode());
        assertEquals(AppError.MALL_ORDER_NOT_FOUND.getMessage(), result.getMsg());
    }
}
