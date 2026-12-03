package com.sqx.app.cabinet.bag.domain.vo;

import lombok.Data;

@Data
public class CabinetCountVo {
    /** 在袋总数 */
    private Long count;
    /** 现货数量 */
    private Long spotCount;
    /** 预售数量 */
    private Long presaleCount;
}
