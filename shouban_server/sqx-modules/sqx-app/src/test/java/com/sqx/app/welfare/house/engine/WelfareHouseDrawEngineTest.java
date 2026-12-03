package com.sqx.app.welfare.house.engine;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WelfareHouseDrawEngineTest {

    @Test
    public void should_assignWinners_when_participantsExist() {
        List<Long> participants = Arrays.asList(1L, 2L, 3L);
        List<Long> winners = WelfareHouseDrawEngine.assignWinners(participants, 2);
        assertEquals(2, winners.size());
        Set<Long> allowed = new HashSet<>(participants);
        for (Long winner : winners) {
            assertTrue(allowed.contains(winner));
        }
    }

    @Test
    public void should_returnEmpty_when_noParticipants() {
        assertTrue(WelfareHouseDrawEngine.assignWinners(Collections.emptyList(), 3).isEmpty());
    }
}
