package com.sqx.app.mall.order.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mall.order.db.mapper.MallOrderLogMapper;
import com.sqx.app.mall.order.db.service.IMallOrderLogService;
import com.sqx.app.mall.order.domain.entity.MallOrderLog;
import org.springframework.stereotype.Service;

@Service
public class IMallOrderLogServiceImpl extends ServiceImpl<MallOrderLogMapper, MallOrderLog> implements IMallOrderLogService {
}
