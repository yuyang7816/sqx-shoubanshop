package com.sqx.app.base.banner.enums;

import lombok.Getter;

/**
 * Banner 展示位分类（与 uniapp 首页/邀请页约定一致）
 */
@Getter
public enum BannerClassify {

    /** 首页顶部轮播 */
    HOME_SWIPER(1, "首页轮播"),
    /** 首页金刚区入口 */
    NAV_GRID(2, "金刚区导航"),
    /** 首页左侧推广图 / 邀请页背景 */
    PROMO_LEFT(3, "推广左图"),
    /** 首页右侧及底部推广区块 */
    PROMO_BLOCK(4, "推广区块");

    private final int code;
    private final String label;

    BannerClassify(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static boolean isValid(Integer value) {
        if (value == null) {
            return false;
        }
        for (BannerClassify item : values()) {
            if (item.code == value) {
                return true;
            }
        }
        return false;
    }
}
