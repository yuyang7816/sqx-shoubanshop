package com.sqx.app.welfare.cdk.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_welfare_cdk_record")
public class WelfareCdkRecord implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long cdkId;
    private Long userId;
    @TableField(value = "redeem_time", fill = FieldFill.INSERT)
    private LocalDateTime redeemTime;
}
