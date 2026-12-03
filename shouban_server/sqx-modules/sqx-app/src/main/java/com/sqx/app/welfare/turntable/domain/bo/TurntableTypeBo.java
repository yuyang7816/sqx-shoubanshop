package com.sqx.app.welfare.turntable.domain.bo;

import lombok.Data;

@Data
public class TurntableTypeBo {
    /** 1秋之 2超神 3每周，默认 1 */
    private Integer turntableType;

    public int resolveType() {
        if (turntableType == null || turntableType < 1 || turntableType > 3) {
            return 1;
        }
        return turntableType;
    }
}
