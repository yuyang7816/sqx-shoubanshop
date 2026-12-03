package com.sqx.app.mall.order.db.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mall.order.db.mapper.MallOrderMapper;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import org.springframework.stereotype.Service;

@Service
public class IMallOrderServiceImpl extends ServiceImpl<MallOrderMapper, MallOrder> implements IMallOrderService {

    @Override
    public MallOrder getByOrderNo(String orderNo) {
        return getOne(new LambdaQueryWrapper<MallOrder>().eq(MallOrder::getOrderNo, orderNo).last("limit 1"));
    }
}
