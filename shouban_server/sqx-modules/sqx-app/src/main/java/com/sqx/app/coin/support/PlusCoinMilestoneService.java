package com.sqx.app.coin.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.coin.db.service.IUserPlusCoinMilestoneService;
import com.sqx.app.coin.domain.entity.UserPlusCoinMilestone;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Component
public class PlusCoinMilestoneService {

    private static final String KEY_1000 = "income_1000";
    private static final String KEY_5000 = "income_5000";

    @Resource
    private PlusCoinDrawConfigSupport plusCoinDrawConfigSupport;
    @Resource
    private IUserPlusCoinMilestoneService iUserPlusCoinMilestoneService;
    @Resource
    private WelfareRewardGranter welfareRewardGranter;

    public void checkAfterIncome(Long userId, BigDecimal totalIncome) {
        if (userId == null || totalIncome == null) {
            return;
        }
        if (totalIncome.compareTo(new BigDecimal("1000")) >= 0) {
            grantTurntableIfAbsent(userId, KEY_1000, plusCoinDrawConfigSupport.milestone1000Turntable(),
                    "累计获得1000 PLUS币里程碑");
        }
        if (totalIncome.compareTo(new BigDecimal("5000")) >= 0) {
            grantTurntableIfAbsent(userId, KEY_5000, plusCoinDrawConfigSupport.milestone5000Turntable(),
                    "累计获得5000 PLUS币里程碑");
        }
    }

    private void grantTurntableIfAbsent(Long userId, String milestoneKey, int turntableCount, String remark) {
        if (turntableCount <= 0) {
            return;
        }
        long exists = iUserPlusCoinMilestoneService.count(new LambdaQueryWrapper<UserPlusCoinMilestone>()
                .eq(UserPlusCoinMilestone::getUserId, userId)
                .eq(UserPlusCoinMilestone::getMilestoneKey, milestoneKey));
        if (exists > 0) {
            return;
        }
        welfareRewardGranter.addTurntableChance(userId, turntableCount);
        UserPlusCoinMilestone milestone = new UserPlusCoinMilestone();
        milestone.setUserId(userId);
        milestone.setMilestoneKey(milestoneKey);
        milestone.setRewardType(WelfareRewardGranter.REWARD_TURNTABLE);
        milestone.setRewardValue(String.valueOf(turntableCount));
        iUserPlusCoinMilestoneService.save(milestone);
    }
}
