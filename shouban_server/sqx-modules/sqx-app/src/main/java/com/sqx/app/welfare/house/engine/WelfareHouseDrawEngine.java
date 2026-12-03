package com.sqx.app.welfare.house.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 赏屋开奖引擎：从参与者中随机抽取中奖用户（每位参与者可中多个奖品）。
 */
public final class WelfareHouseDrawEngine {

    private WelfareHouseDrawEngine() {
    }

    /**
     * 为每件奖品随机分配一名参与者。
     *
     * @param participantUserIds 参与者用户 ID 列表
     * @param prizeCount         奖品数量
     * @return 与奖品顺序对应的中奖用户 ID 列表
     */
    public static List<Long> assignWinners(List<Long> participantUserIds, int prizeCount) {
        if (participantUserIds == null || participantUserIds.isEmpty() || prizeCount <= 0) {
            return Collections.emptyList();
        }
        List<Long> winners = new ArrayList<>(prizeCount);
        for (int i = 0; i < prizeCount; i++) {
            int index = ThreadLocalRandom.current().nextInt(participantUserIds.size());
            winners.add(participantUserIds.get(index));
        }
        return winners;
    }
}
