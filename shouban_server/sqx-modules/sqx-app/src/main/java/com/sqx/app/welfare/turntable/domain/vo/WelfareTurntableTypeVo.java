package com.sqx.app.welfare.turntable.domain.vo;

import lombok.Data;

@Data
public class WelfareTurntableTypeVo {
    /** 固定类型编号：1秋之 2超神 3每周 */
    private Integer id;
    private String name;
    private Integer sortOrder;
}
