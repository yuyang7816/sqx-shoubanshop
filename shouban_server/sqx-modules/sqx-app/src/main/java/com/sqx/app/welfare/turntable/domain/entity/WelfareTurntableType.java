package com.sqx.app.welfare.turntable.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_welfare_turntable_type")
public class WelfareTurntableType implements Serializable {

    @TableId(value = "id", type = IdType.INPUT)
    private Integer id;
    private String name;
    private Integer sortOrder;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
