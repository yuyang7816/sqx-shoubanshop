package com.sqx.app.prize.fan.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_prize_fan_box")
public class PrizeFanBox implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long packId;
    private Integer boxNo;
    /** 0进行中 1已抽完 */
    private Integer status;
    /** 0禁用 1启用 */
    private Integer enabled;
    /** 箱封面图（与套系封面独立） */
    private String coverImageUrl;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
