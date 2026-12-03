package com.sqx.app.base.constants;

/**
 * @author chengming
 * @since 2025/12/19
 */
public interface SysConfigConstant {

    /**
     * 系统配置
     */
    interface Sys {
        /**
         * 用户端小程序appid
         */
        String SYS_USER_MA_APPID = "sys_user_ma_appid";

        /**
         * 用户端小程序secret
         */
        String SYS_USER_MA_SECRET = "sys_user_ma_secret";

        /**
         * h5服务域名配置
         */
        String SYS_H5_DOMAIN = "sys_h5_domain";

        /**
         * 阿里云快递查询 AppCode
         */
        String ALIYUN_EXPRESS_APP_CODE = "aliyun_express_appcode";

        /**
         * 阿里云快递查询接口地址
         */
        String ALIYUN_EXPRESS_API_URL = "aliyun_express_api_url";

        /**
         * 公众号授权登录开关：1=开启 0=关闭
         */
        String SYS_OA_OAUTH_ENABLED = "sys_oa_oauth_enabled";
    }
}
