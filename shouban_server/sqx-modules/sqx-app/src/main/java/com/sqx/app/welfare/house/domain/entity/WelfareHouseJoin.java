package com.sqx.app.welfare.house.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_welfare_house_join")
public class WelfareHouseJoin implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long houseId;
    private Long userId;
    private Integer isWinner;
    @TableField(value = "join_time", fill = FieldFill.INSERT)
    private LocalDateTime joinTime;
}
