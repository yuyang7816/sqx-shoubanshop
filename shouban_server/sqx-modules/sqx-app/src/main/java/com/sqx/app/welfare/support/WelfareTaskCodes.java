package com.sqx.app.welfare.support;

import com.sqx.app.base.enums.AppError;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 福利任务编码白名单：仅允许项目中已实现埋点的任务类型。
 */
public final class WelfareTaskCodes {

    /** 完成首次 PLUS 赏抽奖（超神任务） */
    public static final String FIRST_PLUS_DRAW = "FIRST_PLUS_DRAW";
    /** 完成首笔商城订单支付（超神任务） */
    public static final String FIRST_MALL_ORDER = "FIRST_MALL_ORDER";
    /** 邀请 1 位好友注册（超神任务） */
    public static final String INVITE_FRIEND = "INVITE_FRIEND";
    /** 累计完成 3 次 PLUS 赏抽奖（超神任务） */
    public static final String PLUS_DRAW_3 = "PLUS_DRAW_3";
    /** 今日完成 1 次 PLUS 赏抽奖（秋之日常） */
    public static final String DAILY_PLUS_DRAW = "DAILY_PLUS_DRAW";
    /** 本周邀请 1 位好友注册（每周任务） */
    public static final String WEEKLY_INVITE = "WEEKLY_INVITE";
    /** 本周完成 3 笔商城订单支付（每周任务） */
    public static final String WEEKLY_MALL_3 = "WEEKLY_MALL_3";

    private static final Map<String, String> LABELS;

    static {
        Map<String, String> labels = new LinkedHashMap<>();
        labels.put(FIRST_PLUS_DRAW, "首次 PLUS 赏抽奖");
        labels.put(FIRST_MALL_ORDER, "首笔商城订单");
        labels.put(INVITE_FRIEND, "邀请好友注册");
        labels.put(PLUS_DRAW_3, "累计 3 次 PLUS 赏抽奖");
        labels.put(DAILY_PLUS_DRAW, "今日 PLUS 赏抽奖");
        labels.put(WEEKLY_INVITE, "本周邀请好友");
        labels.put(WEEKLY_MALL_3, "本周 3 笔商城订单");
        LABELS = Collections.unmodifiableMap(labels);
    }

    private static final Set<String> SUPPORTED = Collections.unmodifiableSet(LABELS.keySet());

    private WelfareTaskCodes() {
    }

    public static Set<String> supportedCodes() {
        return SUPPORTED;
    }

    public static Map<String, String> labels() {
        return LABELS;
    }

    public static String labelOf(String taskCode) {
        return LABELS.getOrDefault(taskCode, taskCode);
    }

    public static boolean isSupported(String taskCode) {
        return StringUtils.isNotBlank(taskCode) && SUPPORTED.contains(taskCode.trim());
    }

    public static void assertSupported(String taskCode) {
        if (!isSupported(taskCode)) {
            throw new BizException(AppError.WELFARE_TASK_CODE_UNSUPPORTED);
        }
    }

    public static String supportedCodesHint() {
        return SUPPORTED.stream()
                .map(code -> code + "(" + LABELS.get(code) + ")")
                .collect(Collectors.joining("、"));
    }
}
