package com.sqx.app.welfare.support;

import com.sqx.app.base.enums.AppError;
import org.junit.Test;

import static org.junit.Assert.*;

public class WelfareTaskCodesTest {

    @Test
    public void should_supportImplementedTaskCodes() {
        assertTrue(WelfareTaskCodes.isSupported(WelfareTaskCodes.FIRST_PLUS_DRAW));
        assertTrue(WelfareTaskCodes.isSupported(WelfareTaskCodes.DAILY_PLUS_DRAW));
        assertTrue(WelfareTaskCodes.isSupported(WelfareTaskCodes.WEEKLY_MALL_3));
        assertFalse(WelfareTaskCodes.isSupported("DAILY_SIGN"));
    }

    @Test(expected = com.sqx.common.core.exception.BizException.class)
    public void should_rejectUnsupportedTaskCode() {
        try {
            WelfareTaskCodes.assertSupported("DAILY_SIGN");
        } catch (com.sqx.common.core.exception.BizException e) {
            assertEquals(AppError.WELFARE_TASK_CODE_UNSUPPORTED.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }
}
