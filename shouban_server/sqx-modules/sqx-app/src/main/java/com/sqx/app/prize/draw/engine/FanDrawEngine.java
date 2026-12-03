package com.sqx.app.prize.draw.engine;

import com.sqx.app.prize.fan.domain.entity.PrizeFanItem;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 一番赏库存加权开奖引擎（纯 Java，便于单测）。
 */
public final class FanDrawEngine {

    private FanDrawEngine() {
    }

    public static PrizeFanItem pickOne(List<PrizeFanItem> items) {
        int total = 0;
        for (PrizeFanItem item : items) {
            if (item.getRemainQty() != null && item.getRemainQty() > 0) {
                total += item.getRemainQty();
            }
        }
        if (total <= 0) {
            return null;
        }
        int pick = ThreadLocalRandom.current().nextInt(total);
        int cumulative = 0;
        for (PrizeFanItem item : items) {
            if (item.getRemainQty() == null || item.getRemainQty() <= 0) {
                continue;
            }
            cumulative += item.getRemainQty();
            if (pick < cumulative) {
                return item;
            }
        }
        return items.get(items.size() - 1);
    }

    public static int remainTotal(List<PrizeFanItem> items) {
        int total = 0;
        for (PrizeFanItem item : items) {
            if (item.getRemainQty() != null && item.getRemainQty() > 0) {
                total += item.getRemainQty();
            }
        }
        return total;
    }
}
