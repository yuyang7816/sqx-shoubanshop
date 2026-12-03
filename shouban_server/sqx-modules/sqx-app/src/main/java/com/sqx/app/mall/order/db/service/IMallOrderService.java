package com.sqx.app.mall.order.db.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.app.mall.order.domain.entity.MallOrder;

public interface IMallOrderService extends IService<MallOrder> {
    MallOrder getByOrderNo(String orderNo);
}
