package com.sqx.app.prize.plus.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_prize_plus_draw_tier")
public class PrizePlusDrawTier implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long packId;
    private Integer drawCount;
    private BigDecimal price;
    /** 0隐藏 1显示 */
    private Integer visible;
    private Integer sort;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
