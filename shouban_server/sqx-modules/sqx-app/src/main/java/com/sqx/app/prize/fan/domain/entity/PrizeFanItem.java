package com.sqx.app.prize.fan.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_prize_fan_item")
public class PrizeFanItem implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long boxId;
    private String grade;
    private String name;
    private String imageUrl;
    private Integer totalQty;
    private Integer remainQty;
    private Integer isGift;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
