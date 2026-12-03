package com.sqx.app.prize.draw.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_draw_result")
public class DrawResult implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long drawOrderId;
    private Long userId;
    private String prizeName;
    private String prizeImage;
    private String grade;
    private Integer goodsType;
    private Integer isDuplicate;
    private Integer userChoice;
    private Long cabinetItemId;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
