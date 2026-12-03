package com.sqx.app.welfare.support;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

@Getter
public final class TurntableRewardParser {

    private final int turntableType;
    private final int count;

    private TurntableRewardParser(int turntableType, int count) {
        this.turntableType = turntableType;
        this.count = count;
    }

    public static TurntableRewardParser parse(String rewardValue) {
        if (StringUtils.isBlank(rewardValue)) {
            return new TurntableRewardParser(1, 1);
        }
        String val = rewardValue.trim();
        if (val.contains(":")) {
            String[] parts = val.split(":");
            int type = parsePositive(parts[0], 1);
            int count = parts.length > 1 ? parsePositive(parts[1], 1) : 1;
            return new TurntableRewardParser(clampType(type), Math.max(1, count));
        }
        return new TurntableRewardParser(1, parsePositive(val, 1));
    }

    public static String label(int turntableType, int count) {
        String name;
        switch (clampType(turntableType)) {
            case 2:
                name = "超神转盘";
                break;
            case 3:
                name = "每周转盘";
                break;
            default:
                name = "秋之转盘";
                break;
        }
        return count + "次" + name;
    }

    private static int clampType(int type) {
        if (type < 1 || type > 3) {
            return 1;
        }
        return type;
    }

    private static int parsePositive(String raw, int defaultValue) {
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : defaultValue;
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }
}
