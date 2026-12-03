package com.sqx.app.cabinet.bag.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
public class CabinetBagAdminDetailVo extends CabinetBagAdminVo {

    private Long sourceOrderId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 关联来源订单信息 */
    private CabinetSourceOrderVo sourceOrder;

    /** 关联发货申请（已申请发货/已发货时） */
    private CabinetDeliveryBriefVo deliveryApply;
}
