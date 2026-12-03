package com.sqx.app.prize.draw.engine;

import com.sqx.app.prize.fan.domain.entity.PrizeFanItem;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class FanDrawEngineTest {

    @Test
    public void should_returnNull_when_soldOut() {
        PrizeFanItem item = new PrizeFanItem();
        item.setRemainQty(0);
        assertNull(FanDrawEngine.pickOne(Arrays.asList(item)));
        assertEquals(0, FanDrawEngine.remainTotal(Arrays.asList(item)));
    }

    @Test
    public void should_pickItem_when_stockAvailable() {
        List<PrizeFanItem> items = Arrays.asList(
                fanItem("A", 1),
                fanItem("B", 9)
        );
        PrizeFanItem picked = FanDrawEngine.pickOne(items);
        assertNotNull(picked);
        assertTrue(picked.getName().equals("A") || picked.getName().equals("B"));
        assertEquals(10, FanDrawEngine.remainTotal(items));
    }

    @Test
    public void should_returnNull_when_itemsEmpty() {
        assertNull(FanDrawEngine.pickOne(Collections.emptyList()));
        assertEquals(0, FanDrawEngine.remainTotal(Collections.emptyList()));
    }

    @Test
    public void should_returnNull_when_allRemainQtyNull() {
        PrizeFanItem item = new PrizeFanItem();
        item.setName("空库存");
        item.setRemainQty(null);
        assertNull(FanDrawEngine.pickOne(Arrays.asList(item)));
        assertEquals(0, FanDrawEngine.remainTotal(Arrays.asList(item)));
    }

    @Test
    public void should_ignoreZeroAndNullRemainQty_when_picking() {
        PrizeFanItem nullQty = new PrizeFanItem();
        nullQty.setName("无效");
        nullQty.setRemainQty(null);
        List<PrizeFanItem> items = Arrays.asList(nullQty, fanItem("有效", 5), fanItem("售罄", 0));
        for (int i = 0; i < 20; i++) {
            assertEquals("有效", FanDrawEngine.pickOne(items).getName());
        }
    }

    @Test
    public void should_favorHigherStock_when_weightedPick() {
        List<PrizeFanItem> items = Arrays.asList(
                fanItem("稀有", 1),
                fanItem("普通", 99)
        );
        Map<String, Integer> counter = new HashMap<>();
        for (int i = 0; i < 500; i++) {
            PrizeFanItem picked = FanDrawEngine.pickOne(items);
            counter.merge(picked.getName(), 1, Integer::sum);
        }
        assertTrue(counter.get("普通") > counter.get("稀有"));
    }

    @Test
    public void should_pickOnlyAvailableItem_when_singleStock() {
        List<PrizeFanItem> items = Collections.singletonList(fanItem("LastOne", 1));
        for (int i = 0; i < 10; i++) {
            assertEquals("LastOne", FanDrawEngine.pickOne(items).getName());
        }
    }

    @Test
    public void should_remainTotalSumPositiveQty_when_mixedItems() {
        List<PrizeFanItem> items = Arrays.asList(
                fanItem("A", 3),
                fanItem("B", 0),
                fanItem("C", 7)
        );
        assertEquals(10, FanDrawEngine.remainTotal(items));
    }

    @Test
    public void should_remainTotalZero_when_allSoldOut() {
        List<PrizeFanItem> items = Arrays.asList(
                fanItem("A", 0),
                fanItem("B", -1)
        );
        assertEquals(0, FanDrawEngine.remainTotal(items));
        assertNull(FanDrawEngine.pickOne(items));
    }

    @Test
    public void should_notMutateItems_when_pickOne() {
        PrizeFanItem item = fanItem("A", 5);
        FanDrawEngine.pickOne(Collections.singletonList(item));
        assertEquals(Integer.valueOf(5), item.getRemainQty());
    }

    private PrizeFanItem fanItem(String name, int remain) {
        PrizeFanItem item = new PrizeFanItem();
        item.setName(name);
        item.setRemainQty(remain);
        return item;
    }
}
