package com.sqx.app.cabinet.delivery.db.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.cabinet.delivery.db.mapper.DeliveryApplyMapper;
import com.sqx.app.cabinet.delivery.db.service.IDeliveryApplyService;
import com.sqx.app.cabinet.delivery.domain.entity.DeliveryApply;
import org.springframework.stereotype.Service;

@Service
public class IDeliveryApplyServiceImpl extends ServiceImpl<DeliveryApplyMapper, DeliveryApply>
        implements IDeliveryApplyService {

    @Override
    public DeliveryApply getByApplyNo(String applyNo) {
        return getOne(new LambdaQueryWrapper<DeliveryApply>()
                .eq(DeliveryApply::getApplyNo, applyNo)
                .last("limit 1"));
    }
}
