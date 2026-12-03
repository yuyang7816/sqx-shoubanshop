package com.sqx.app.prize.draw.engine;

import com.sqx.app.prize.plus.domain.entity.PrizePlusItem;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.concurrent.ThreadLocalRandom;

/**
 * PLUS赏概率开奖引擎（纯 Java，便于单测）。
 */
public final class PlusDrawEngine {

    private PlusDrawEngine() {
    }

    /**
     * 剩余可抽次数：任一赏品配置了 stock 则求和；全部 stock 为 null 表示不限。
     */
    public static Integer remainTotal(List<PrizePlusItem> items) {
        if (items == null || items.isEmpty()) {
            return 0;
        }
        boolean hasFiniteStock = items.stream().anyMatch(item -> item.getStock() != null);
        if (!hasFiniteStock) {
            return null;
        }
        int total = 0;
        for (PrizePlusItem item : items) {
            if (item.getStock() != null && item.getStock() > 0) {
                total += item.getStock();
            }
        }
        return total;
    }

    public static boolean isAvailable(PrizePlusItem item) {
        return item != null && (item.getStock() == null || item.getStock() > 0);
    }

    public static List<PrizePlusItem> filterAvailable(List<PrizePlusItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
                .filter(PlusDrawEngine::isAvailable)
                .collect(Collectors.toList());
    }

    public static List<PrizePlusItem> draw(List<PrizePlusItem> pool, int count) {
        if (pool == null || pool.isEmpty()) {
            return Collections.emptyList();
        }
        if (count <= 0) {
            return Collections.emptyList();
        }
        List<PrizePlusItem> results = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            results.add(drawOne(pool));
        }
        return results;
    }

    public static PrizePlusItem drawOne(List<PrizePlusItem> pool) {
        BigDecimal total = BigDecimal.ZERO;
        for (PrizePlusItem item : pool) {
            if (item.getProbability() != null && item.getProbability().compareTo(BigDecimal.ZERO) > 0) {
                total = total.add(item.getProbability());
            }
        }
        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            return pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
        }
        double rand = ThreadLocalRandom.current().nextDouble(total.doubleValue());
        double cumulative = 0;
        for (PrizePlusItem item : pool) {
            if (item.getProbability() == null || item.getProbability().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            cumulative += item.getProbability().doubleValue();
            if (rand <= cumulative) {
                return item;
            }
        }
        return pool.get(pool.size() - 1);
    }
}
