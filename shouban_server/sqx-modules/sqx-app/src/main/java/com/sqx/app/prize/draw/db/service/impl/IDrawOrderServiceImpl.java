package com.sqx.app.prize.draw.db.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.prize.draw.db.mapper.DrawOrderMapper;
import com.sqx.app.prize.draw.db.service.IDrawOrderService;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;
import org.springframework.stereotype.Service;

@Service
public class IDrawOrderServiceImpl extends ServiceImpl<DrawOrderMapper, DrawOrder> implements IDrawOrderService {

    @Override
    public DrawOrder getByOrderNo(String orderNo) {
        return getOne(new LambdaQueryWrapper<DrawOrder>().eq(DrawOrder::getOrderNo, orderNo).last("limit 1"));
    }
}
