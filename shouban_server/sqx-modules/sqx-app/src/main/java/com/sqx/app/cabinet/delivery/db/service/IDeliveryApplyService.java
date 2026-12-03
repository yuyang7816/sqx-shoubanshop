package com.sqx.app.cabinet.delivery.db.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.app.cabinet.delivery.domain.entity.DeliveryApply;

public interface IDeliveryApplyService extends IService<DeliveryApply> {

    DeliveryApply getByApplyNo(String applyNo);
}
