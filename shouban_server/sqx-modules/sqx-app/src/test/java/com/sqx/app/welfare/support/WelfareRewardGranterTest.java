package com.sqx.app.welfare.support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WelfareRewardGranterTest {

    private final WelfareRewardGranter granter = new WelfareRewardGranter();

    @Test
    void normalizeTurntableType_shouldClampToValidRange() {
        assertEquals(1, granter.normalizeTurntableType(null));
        assertEquals(1, granter.normalizeTurntableType(0));
        assertEquals(1, granter.normalizeTurntableType(1));
        assertEquals(2, granter.normalizeTurntableType(2));
        assertEquals(3, granter.normalizeTurntableType(3));
        assertEquals(1, granter.normalizeTurntableType(99));
    }
}
