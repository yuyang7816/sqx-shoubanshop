package com.sqx.app.welfare.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.coin.db.service.IPlusCoinLedgerService;
import com.sqx.app.coin.db.service.IUserPlusCoinService;
import com.sqx.app.coin.domain.entity.PlusCoinLedger;
import com.sqx.app.coin.domain.entity.UserPlusCoin;
import com.sqx.app.coupon.service.CouponService;
import com.sqx.common.redis.utils.RedisUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Component
public class WelfareRewardGranter {

    public static final int REWARD_PLUS_COIN = 1;
    public static final int REWARD_TURNTABLE = 2;
    public static final int REWARD_COUPON = 3;

    public static final int BIZ_TASK = 1;
    public static final int BIZ_DRAW = 2;
    public static final int BIZ_TURNTABLE = 3;
    public static final int BIZ_CDK = 4;
    public static final int BIZ_INVITE = 5;
    public static final int BIZ_EXCHANGE_COUPON = 6;
    public static final int BIZ_EXCHANGE_TURNTABLE = 7;
    public static final int BIZ_DELIVERY_FREIGHT = 8;
    public static final int BIZ_MALL_FREIGHT = 10;
    public static final int BIZ_ADMIN = 9;
    /** 邀请：下级商城订单完成分佣 */
    public static final int BIZ_INVITE_ORDER_L1 = 11;
    /** 邀请：下下级商城订单完成分佣 */
    public static final int BIZ_INVITE_ORDER_L2 = 12;

    private static final String TURNTABLE_CHANCE_KEY = "welfare:turntable:chance:";
    /** 旧版未分类型时的 Redis key：welfare:turntable:chance:{userId} */
    private static final String TURNTABLE_CHANCE_LEGACY_KEY = "welfare:turntable:chance:";

    @Resource
    private IUserPlusCoinService iUserPlusCoinService;
    @Resource
    private IPlusCoinLedgerService iPlusCoinLedgerService;
    @Resource
    private CouponService couponService;

    public void grant(Long userId, Integer rewardType, String rewardValue, Integer bizType, Long bizId, String remark) {
        if (rewardType == null) {
            return;
        }
        switch (rewardType) {
            case REWARD_PLUS_COIN:
                grantPlusCoin(userId, new BigDecimal(rewardValue), bizType, bizId, remark);
                break;
            case REWARD_TURNTABLE:
                TurntableRewardParser parsed = TurntableRewardParser.parse(rewardValue);
                addTurntableChance(userId, parsed.getCount(), parsed.getTurntableType());
                break;
            case REWARD_COUPON:
                couponService.receive(userId, Long.parseLong(rewardValue));
                break;
            default:
                break;
        }
    }

    public void grantPlusCoinIfAbsent(Long userId, BigDecimal amount, Integer bizType, Long bizId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null || bizId == null) {
            return;
        }
        long exists = iPlusCoinLedgerService.count(new LambdaQueryWrapper<PlusCoinLedger>()
                .eq(PlusCoinLedger::getUserId, userId)
                .eq(PlusCoinLedger::getBizType, bizType)
                .eq(PlusCoinLedger::getBizId, bizId));
        if (exists > 0) {
            return;
        }
        grantPlusCoin(userId, amount, bizType, bizId, remark);
    }

    public void grantPlusCoin(Long userId, BigDecimal amount, Integer bizType, Long bizId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        UserPlusCoin account = iUserPlusCoinService.getOne(new LambdaQueryWrapper<UserPlusCoin>()
                .eq(UserPlusCoin::getUserId, userId));
        if (account == null) {
            account = new UserPlusCoin();
            account.setUserId(userId);
            account.setBalance(amount);
            account.setTotalIncome(amount);
            account.setTotalExpense(BigDecimal.ZERO);
            iUserPlusCoinService.save(account);
        } else {
            BigDecimal balance = account.getBalance() == null ? BigDecimal.ZERO : account.getBalance();
            BigDecimal totalIncome = account.getTotalIncome() == null ? BigDecimal.ZERO : account.getTotalIncome();
            account.setBalance(balance.add(amount));
            account.setTotalIncome(totalIncome.add(amount));
            iUserPlusCoinService.updateById(account);
        }
        PlusCoinLedger ledger = new PlusCoinLedger();
        ledger.setUserId(userId);
        ledger.setDirection(1);
        ledger.setAmount(amount);
        ledger.setBizType(bizType);
        ledger.setBizId(bizId);
        ledger.setRemark(StringUtils.defaultIfBlank(remark, "福利奖励"));
        iPlusCoinLedgerService.save(ledger);
    }

    public long getTurntableChance(Long userId) {
        return getTurntableChance(userId, 1);
    }

    public long getTurntableChance(Long userId, int turntableType) {
        int type = normalizeTurntableType(turntableType);
        migrateLegacyTurntableChance(userId, type);
        return RedisUtil.getAtomicValue(buildTurntableKey(userId, type));
    }

    public int normalizeTurntableType(Integer turntableType) {
        if (turntableType == null || turntableType < 1 || turntableType > 3) {
            return 1;
        }
        return turntableType;
    }

    public void addTurntableChance(Long userId, int count) {
        addTurntableChance(userId, count, 1);
    }

    public void addTurntableChance(Long userId, int count, int turntableType) {
        if (count <= 0) {
            return;
        }
        int type = normalizeTurntableType(turntableType);
        for (int i = 0; i < count; i++) {
            RedisUtil.incrAtomicValue(buildTurntableKey(userId, type));
        }
    }

    public boolean consumeTurntableChance(Long userId) {
        return consumeTurntableChance(userId, 1);
    }

    public boolean consumeTurntableChance(Long userId, int turntableType) {
        if (userId == null) {
            return false;
        }
        int type = normalizeTurntableType(turntableType);
        long after = RedisUtil.decrAtomicValue(buildTurntableKey(userId, type));
        if (after < 0) {
            RedisUtil.incrAtomicValue(buildTurntableKey(userId, type));
            return false;
        }
        return true;
    }

    public void adjustTurntableChance(Long userId, int delta) {
        adjustTurntableChance(userId, delta, 1);
    }

    public void adjustTurntableChance(Long userId, int delta, int turntableType) {
        if (userId == null || delta == 0) {
            return;
        }
        int type = normalizeTurntableType(turntableType);
        if (delta > 0) {
            addTurntableChance(userId, delta, type);
            return;
        }
        int reduce = Math.abs(delta);
        for (int i = 0; i < reduce; i++) {
            if (!consumeTurntableChance(userId, type)) {
                break;
            }
        }
    }

    private String buildTurntableKey(Long userId, int turntableType) {
        return TURNTABLE_CHANCE_KEY + normalizeTurntableType(turntableType) + ":" + userId;
    }

    private void migrateLegacyTurntableChance(Long userId, int turntableType) {
        if (userId == null || turntableType != 1) {
            return;
        }
        String legacyKey = TURNTABLE_CHANCE_LEGACY_KEY + userId;
        long legacy = RedisUtil.getAtomicValue(legacyKey);
        if (legacy <= 0) {
            return;
        }
        addTurntableChance(userId, (int) legacy, 1);
        RedisUtil.setAtomicValue(legacyKey, 0L);
    }

    public void adjustPlusCoin(Long userId, BigDecimal delta, String remark) {
        if (userId == null || delta == null || delta.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        if (delta.compareTo(BigDecimal.ZERO) > 0) {
            grantPlusCoin(userId, delta, BIZ_ADMIN, userId, remark);
            return;
        }
        UserPlusCoin account = iUserPlusCoinService.getOne(new LambdaQueryWrapper<UserPlusCoin>()
                .eq(UserPlusCoin::getUserId, userId));
        if (account == null) {
            return;
        }
        BigDecimal balance = account.getBalance() == null ? BigDecimal.ZERO : account.getBalance();
        BigDecimal totalExpense = account.getTotalExpense() == null ? BigDecimal.ZERO : account.getTotalExpense();
        BigDecimal amount = delta.abs();
        BigDecimal next = balance.subtract(amount);
        if (next.compareTo(BigDecimal.ZERO) < 0) {
            next = BigDecimal.ZERO;
            amount = balance;
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        account.setBalance(next);
        account.setTotalExpense(totalExpense.add(amount));
        iUserPlusCoinService.updateById(account);
        PlusCoinLedger ledger = new PlusCoinLedger();
        ledger.setUserId(userId);
        ledger.setDirection(2);
        ledger.setAmount(amount);
        ledger.setBizType(BIZ_ADMIN);
        ledger.setBizId(userId);
        ledger.setRemark(StringUtils.defaultIfBlank(remark, "管理员扣减"));
        iPlusCoinLedgerService.save(ledger);
    }
}
