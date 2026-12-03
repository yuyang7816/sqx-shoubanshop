package com.sqx.app.feedback.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_feedback")
public class Feedback implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /** 提交用户 ID */
    private Long userId;
    /** 联系方式 */
    private String contact;
    /** 反馈正文 */
    private String content;
    /** 客户端上报的原始 JSON（uniapp opinion 字段） */
    @TableField("device_info")
    private String deviceInfo;
    /** 处理状态：0待处理 */
    private Integer status;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
