package com.sqx.app.welfare.house.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@TableName("tb_welfare_house_prize")
public class WelfareHousePrize implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long houseId;
    private Long demonItemId;
    private String prizeName;
    private String prizeImage;
    /** 中奖用户 ID（开奖后写入） */
    private Long winnerUserId;
}
