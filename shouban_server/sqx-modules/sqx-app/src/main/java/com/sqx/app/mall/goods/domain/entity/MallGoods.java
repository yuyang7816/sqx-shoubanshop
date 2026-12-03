package com.sqx.app.mall.goods.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("tb_mall_goods")
public class MallGoods implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String name;
    private String category;
    private String imageUrl;
    private String images;
    private BigDecimal price;
    private BigDecimal originPrice;
    private Integer stock;
    private Integer sales;
    private Integer goodsType;
    private String tag;
    private String brand;
    private String dimensions;
    private BigDecimal releasePrice;
    private String detail;
    private String detailImages;
    private Integer status;
    private Integer sort;
    /** 单独基础运费（元），null 表示跟随全局 mall_freight_base */
    @TableField(value = "freight_base", updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal freightBase;
    /** 单独包邮门槛（元），null 表示跟随全局 mall_freight_free_amount */
    @TableField(value = "freight_free_amount", updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal freightFreeAmount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
