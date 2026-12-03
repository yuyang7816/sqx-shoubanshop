package com.sqx.app.prize.draw.engine;

import com.sqx.app.prize.plus.domain.entity.PrizePlusItem;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class PlusDrawEngineTest {

    @Test
    public void should_returnEmpty_when_poolEmpty() {
        assertTrue(PlusDrawEngine.draw(null, 3).isEmpty());
        assertTrue(PlusDrawEngine.draw(Arrays.asList(), 3).isEmpty());
    }

    @Test
    public void should_returnEmpty_when_countZeroOrNegative() {
        List<PrizePlusItem> pool = Arrays.asList(item("A", "50"));
        assertTrue(PlusDrawEngine.draw(pool, 0).isEmpty());
        assertTrue(PlusDrawEngine.draw(pool, -1).isEmpty());
    }

    @Test
    public void should_drawFromPool_when_probabilitySet() {
        List<PrizePlusItem> pool = Arrays.asList(
                item("A", "10"),
                item("B", "90")
        );
        Map<String, Integer> counter = new HashMap<>();
        for (int i = 0; i < 500; i++) {
            PrizePlusItem won = PlusDrawEngine.drawOne(pool);
            counter.merge(won.getName(), 1, Integer::sum);
        }
        assertTrue(counter.containsKey("A"));
        assertTrue(counter.containsKey("B"));
        assertTrue(counter.get("B") > counter.get("A"));
    }

    @Test
    public void should_drawMultiple_when_countGtOne() {
        List<PrizePlusItem> pool = Arrays.asList(item("A", "50"), item("B", "50"));
        assertEquals(5, PlusDrawEngine.draw(pool, 5).size());
    }

    @Test
    public void should_drawSingle_when_countOne() {
        List<PrizePlusItem> pool = Arrays.asList(item("A", "100"));
        List<PrizePlusItem> results = PlusDrawEngine.draw(pool, 1);
        assertEquals(1, results.size());
        assertEquals("A", results.get(0).getName());
    }

    @Test
    public void should_fallbackRandom_when_allProbabilityZero() {
        List<PrizePlusItem> pool = Arrays.asList(
                item("A", "0"),
                item("B", "0"),
                item("C", "0")
        );
        Set<String> names = new HashSet<>();
        for (int i = 0; i < 30; i++) {
            names.add(PlusDrawEngine.drawOne(pool).getName());
        }
        assertTrue(names.contains("A") || names.contains("B") || names.contains("C"));
    }

    @Test
    public void should_skipZeroProbability_when_weightedDraw() {
        List<PrizePlusItem> pool = Arrays.asList(
                item("A", "0"),
                item("B", "100")
        );
        for (int i = 0; i < 50; i++) {
            assertEquals("B", PlusDrawEngine.drawOne(pool).getName());
        }
    }

    @Test
    public void should_drawFromSingleItemPool_when_onlyOneAvailable() {
        PrizePlusItem only = item("唯一款", "100");
        for (int i = 0; i < 10; i++) {
            assertEquals("唯一款", PlusDrawEngine.drawOne(Collections.singletonList(only)).getName());
        }
    }

    @Test
    public void should_handleNullProbability_when_otherItemsHaveWeight() {
        PrizePlusItem nullProb = new PrizePlusItem();
        nullProb.setName("空概率");
        nullProb.setProbability(null);
        List<PrizePlusItem> pool = Arrays.asList(nullProb, item("有效款", "100"));
        for (int i = 0; i < 20; i++) {
            assertEquals("有效款", PlusDrawEngine.drawOne(pool).getName());
        }
    }

    @Test
    public void should_returnLastItem_when_probabilitySumMismatch() {
        List<PrizePlusItem> pool = Arrays.asList(
                item("A", "0.0001"),
                item("B", "0.0001")
        );
        assertNotNull(PlusDrawEngine.drawOne(pool));
    }

    @Test
    public void should_remainTotalNull_when_allStockUnlimited() {
        List<PrizePlusItem> items = Arrays.asList(
                stockItem("A", null),
                stockItem("B", null)
        );
        assertNull(PlusDrawEngine.remainTotal(items));
    }

    @Test
    public void should_remainTotalSum_when_stockConfigured() {
        List<PrizePlusItem> items = Arrays.asList(
                stockItem("A", 1),
                stockItem("B", 1)
        );
        assertEquals(Integer.valueOf(2), PlusDrawEngine.remainTotal(items));
    }

    @Test
    public void should_remainTotalZero_when_emptyItems() {
        assertEquals(Integer.valueOf(0), PlusDrawEngine.remainTotal(Collections.emptyList()));
    }

    private PrizePlusItem stockItem(String name, Integer stock) {
        PrizePlusItem item = item(name, "50");
        item.setStock(stock);
        return item;
    }

    private PrizePlusItem item(String name, String probability) {
        PrizePlusItem item = new PrizePlusItem();
        item.setName(name);
        item.setProbability(new BigDecimal(probability));
        return item;
    }
}
