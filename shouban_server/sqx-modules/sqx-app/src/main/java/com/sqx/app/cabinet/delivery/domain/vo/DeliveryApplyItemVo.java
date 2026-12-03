package com.sqx.app.cabinet.delivery.domain.vo;

import lombok.Data;

@Data
public class DeliveryApplyItemVo {
    private Long id;
    /** 赏品名称 */
    private String name;
    private String imageUrl;
    /** 1现货 2预售 */
    private Integer goodsType;
    /** 1商城 2PLUS 3一番赏 */
    private Integer source;
    /** 0在袋 1已申请发货 2已入魔王柜 3已发货 */
    private Integer status;
}
