package com.sqx.common.file.enums;

import com.sqx.common.core.enums.IErrorCode;

/**
 * @author chengming
 * @since 2025/5/14
 */
public enum FileError implements IErrorCode {

    UPLOAD_FAILED(1050001, "文件上传失败"),
    NONSUPPORT_EMPTY_FILE(1050002, "不能上传空文件"),
    PUBLIC_URL_NOT_CONFIGURED(1050003, "请配置公网 HTTPS 图片域名 file_public_base_url（本地上传时使用）"),
    OSS_NOT_CONFIGURED(1050004, "请配置阿里云 OSS：file_endpoint、file_bucket、file_ali_oss_accessKeyId、file_ali_oss_secretAccessKey、file_cdn_domain"),
    ;

    private final Integer code;
    private final String message;

    FileError(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
