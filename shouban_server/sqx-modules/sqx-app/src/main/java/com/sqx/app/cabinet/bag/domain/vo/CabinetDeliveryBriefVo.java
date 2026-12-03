package com.sqx.app.cabinet.bag.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CabinetDeliveryBriefVo {

    private Long id;
    private String applyNo;
    private Integer status;
    private String statusText;
    private String expressCompany;
    private String expressNo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime shipTime;

    /** 是否已填写物流信息，可查询轨迹 */
    private Boolean canViewLogistics;
}
