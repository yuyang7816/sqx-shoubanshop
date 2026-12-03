package com.sqx.app.welfare.turntable.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TurntablePrizeVo {
    private Long id;
    private String name;
    private Integer turntableType;
    private String prizeImage;
    private Integer prizeType;
    private String prizeValue;
    private BigDecimal probability;
    private Integer sort;
}
