package com.sqx.app.welfare.turntable.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@TableName("tb_welfare_turntable_prize")
public class WelfareTurntablePrize implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String name;
    /** 1秋之 2超神 3每周 */
    private Integer turntableType;
    private String prizeImage;
    /** 1PLUS币 2优惠券 3实物 */
    private Integer prizeType;
    private String prizeValue;
    private BigDecimal probability;
    private Integer sort;
}
