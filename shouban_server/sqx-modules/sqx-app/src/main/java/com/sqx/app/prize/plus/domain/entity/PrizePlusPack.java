package com.sqx.app.prize.plus.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_prize_plus_pack")
public class PrizePlusPack implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String name;
    private String imageUrl;
    /** 详情页顶部轮播背景图 */
    private String bgImageUrl;
    private BigDecimal priceSingle;
    private BigDecimal priceFive;
    private BigDecimal priceTen;
    /** 0普通 1福利专享(PLUS币+现金) */
    private Integer packType;
    /** 福利套系每抽消耗 PLUS 币 */
    private Integer plusCoinCost;
    private Integer status;
    private Integer sort;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
