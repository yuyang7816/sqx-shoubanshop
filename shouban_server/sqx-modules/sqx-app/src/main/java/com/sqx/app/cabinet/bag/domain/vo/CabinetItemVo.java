package com.sqx.app.cabinet.bag.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CabinetItemVo {
    private Long id;
    private String name;
    private String imageUrl;
    /** 1现货 2预售 */
    private Integer goodsType;
    /** 1商城入袋 2PLUS 3一番赏 */
    private Integer source;
    /** 来源中文名 */
    private String sourceName;
    /** 0在袋 1已申请发货 2已入魔王柜 3已发货 */
    private Integer status;
    /** 来源订单ID */
    private Long sourceOrderId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
