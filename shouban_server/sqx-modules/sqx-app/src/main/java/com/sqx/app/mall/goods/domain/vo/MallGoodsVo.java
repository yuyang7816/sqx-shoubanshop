package com.sqx.app.mall.goods.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MallGoodsVo {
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
    private BigDecimal freightBase;
    private BigDecimal freightFreeAmount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
