package com.sqx.app.cabinet.demon.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DemonCabinetItemVo {
    private Long id;
    private String name;
    private String imageUrl;
    private Integer goodsType;
    private Integer status;
    private LocalDateTime storedTime;
}
