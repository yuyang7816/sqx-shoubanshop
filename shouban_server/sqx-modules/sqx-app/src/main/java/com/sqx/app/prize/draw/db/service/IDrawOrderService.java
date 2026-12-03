package com.sqx.app.prize.draw.db.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;

public interface IDrawOrderService extends IService<DrawOrder> {
    DrawOrder getByOrderNo(String orderNo);
}
