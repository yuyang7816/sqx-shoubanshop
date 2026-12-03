package com.sqx.app.prize.draw.domain.vo;

import lombok.Data;

@Data
public class DrawResultVo {
    private Long id;
    private String prizeName;
    private String prizeImage;
    private String grade;
    private Integer goodsType;
    private Integer isDuplicate;
    private Integer userChoice;
    private Long cabinetItemId;
}
