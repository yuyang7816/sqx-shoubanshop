package com.sqx.app.welfare.house.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_welfare_house")
public class WelfareHouse implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String name;
    private String intro;
    /** 1官方 2玩家 */
    private Integer houseType;
    /** 1无密码 2需密码 */
    private Integer roomType;
    /** 房间密码，roomType=2 时有效 */
    private String roomPassword;
    /** 1定时开奖 2手动开奖 */
    private Integer openType;
    /** 定时开奖时间 */
    private LocalDateTime drawTime;
    private Long creatorId;
    private BigDecimal totalValue;
    private Integer joinCount;
    private Integer prizeCount;
    /** 0草稿 1进行中 2已结束 */
    private Integer status;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
