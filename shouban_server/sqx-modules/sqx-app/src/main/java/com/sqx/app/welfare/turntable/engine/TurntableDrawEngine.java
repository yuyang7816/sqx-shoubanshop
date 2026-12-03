package com.sqx.app.welfare.turntable.engine;

import com.sqx.app.welfare.turntable.domain.entity.WelfareTurntablePrize;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 转盘概率开奖引擎（纯 Java，便于单测）。
 */
public final class TurntableDrawEngine {

    private TurntableDrawEngine() {
    }

    public static WelfareTurntablePrize drawOne(List<WelfareTurntablePrize> pool) {
        if (pool == null || pool.isEmpty()) {
            return null;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (WelfareTurntablePrize item : pool) {
            if (item.getProbability() != null && item.getProbability().compareTo(BigDecimal.ZERO) > 0) {
                total = total.add(item.getProbability());
            }
        }
        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            return pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
        }
        double rand = ThreadLocalRandom.current().nextDouble(total.doubleValue());
        double cumulative = 0;
        for (WelfareTurntablePrize item : pool) {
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
