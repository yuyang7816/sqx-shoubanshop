package com.sqx.app.coin.support;

import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PlusCoinConfigSupport {

    public static final String KEY_PER_YUAN = "plus_coin_per_yuan";
    public static final String KEY_FREIGHT_MAX_RATIO = "plus_coin_freight_max_ratio";
    public static final String KEY_TURNTABLE_COST = "plus_coin_turntable_cost";
    public static final String KEY_TURNTABLE_DAILY_MAX = "plus_coin_turntable_daily_max";

    @Resource
    private ISysConfigService iSysConfigService;

    public int coinsPerYuan() {
        return Math.max(1, readInt(KEY_PER_YUAN, 100));
    }

    public BigDecimal freightMaxDeductRatio() {
        BigDecimal ratio = readDecimal(KEY_FREIGHT_MAX_RATIO, BigDecimal.ONE);
        if (ratio.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        if (ratio.compareTo(BigDecimal.ONE) > 0) {
            return BigDecimal.ONE;
        }
        return ratio;
    }

    public int turntableCost() {
        return Math.max(1, readInt(KEY_TURNTABLE_COST, 200));
    }

    public int turntableDailyMax() {
        return Math.max(0, readInt(KEY_TURNTABLE_DAILY_MAX, 5));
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
