package com.sqx.app.feedback.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "意见反馈（管理端）")
public class FeedbackVo {

    @Schema(description = "反馈 ID")
    private Long id;

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "联系方式")
    private String contact;

    @Schema(description = "反馈正文")
    private String content;

    @Schema(description = "客户端上报原始 JSON")
    private String deviceInfo;

    @Schema(description = "处理状态：0待处理 1已处理")
    private Integer status;

    @Schema(description = "提交时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
