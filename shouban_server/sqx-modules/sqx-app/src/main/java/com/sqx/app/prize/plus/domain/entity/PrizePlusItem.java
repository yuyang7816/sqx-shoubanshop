package com.sqx.app.prize.plus.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_prize_plus_item")
public class PrizePlusItem implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long packId;
    private String grade;
    private String name;
    private String imageUrl;
    private BigDecimal probability;
    private Integer goodsType;
    private Integer stock;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
