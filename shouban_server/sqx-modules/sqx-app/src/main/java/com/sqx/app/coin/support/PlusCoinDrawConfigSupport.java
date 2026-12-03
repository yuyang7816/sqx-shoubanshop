package com.sqx.app.coin.support;

import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PlusCoinDrawConfigSupport {

    public static final String KEY_PER_YUAN = "plus_coin_per_yuan";
    public static final String KEY_MAX_COINS = "plus_coin_draw_max_coins";
    public static final String KEY_MAX_RATIO = "plus_coin_draw_max_ratio";
    public static final String KEY_DAILY_MAX = "plus_coin_draw_daily_max";
    public static final String KEY_ENABLED = "plus_coin_draw_enabled";
    public static final String KEY_MILESTONE_1000 = "plus_coin_milestone_1000_turntable";
    public static final String KEY_MILESTONE_5000 = "plus_coin_milestone_5000_turntable";

    @Resource
    private ISysConfigService iSysConfigService;

    public boolean isDrawDeductEnabled() {
        return "1".equals(StringUtils.trimToEmpty(iSysConfigService.getConfigValue(KEY_ENABLED)));
    }

    public int coinsPerYuan() {
        return Math.max(1, readInt(KEY_PER_YUAN, 100));
    }

    public int maxCoinsPerOrder() {
        return Math.max(0, readInt(KEY_MAX_COINS, 200));
    }

    public BigDecimal maxDeductRatio() {
        BigDecimal ratio = readDecimal(KEY_MAX_RATIO, new BigDecimal("0.5"));
        if (ratio.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        if (ratio.compareTo(BigDecimal.ONE) > 0) {
            return BigDecimal.ONE;
        }
        return ratio;
    }

    public int dailyMaxCoins() {
        return Math.max(0, readInt(KEY_DAILY_MAX, 500));
    }

    public int milestone1000Turntable() {
        return Math.max(0, readInt(KEY_MILESTONE_1000, 2));
    }

    public int milestone5000Turntable() {
        return Math.max(0, readInt(KEY_MILESTONE_5000, 5));
    }

    public BigDecimal coinsToYuan(int coins) {
        if (coins <= 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(coins)
                .divide(BigDecimal.valueOf(coinsPerYuan()), 2, RoundingMode.DOWN);
    }

    private int readInt(String key, int defaultValue) {
        try {
            String val = iSysConfigService.getConfigValue(key);
            if (StringUtils.isBlank(val)) {
                return defaultValue;
            }
            return Integer.parseInt(val.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private BigDecimal readDecimal(String key, BigDecimal defaultValue) {
        try {
            String val = iSysConfigService.getConfigValue(key);
            if (StringUtils.isBlank(val)) {
                return defaultValue;
            }
            return new BigDecimal(val.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
