package com.sqx.app.mall.order.refund.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mall.order.refund.db.mapper.MallRefundMapper;
import com.sqx.app.mall.order.refund.db.service.IMallRefundService;
import com.sqx.app.mall.order.refund.domain.entity.MallRefund;
import org.springframework.stereotype.Service;

@Service
public class IMallRefundServiceImpl extends ServiceImpl<MallRefundMapper, MallRefund> implements IMallRefundService {
}
