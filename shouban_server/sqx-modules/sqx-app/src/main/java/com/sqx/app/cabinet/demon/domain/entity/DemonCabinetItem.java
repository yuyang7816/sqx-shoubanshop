package com.sqx.app.cabinet.demon.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_demon_cabinet_item")
public class DemonCabinetItem implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String name;
    private String imageUrl;
    private Integer goodsType;
    private Long sourceDrawResultId;
    private Integer status;
    @TableField(value = "stored_time", fill = FieldFill.INSERT)
    private LocalDateTime storedTime;
}
