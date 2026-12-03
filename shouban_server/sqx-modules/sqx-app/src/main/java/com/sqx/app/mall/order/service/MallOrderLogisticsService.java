package com.sqx.app.mall.order.service;

import com.sqx.app.mall.order.domain.bo.MallOrderIdBo;
import com.sqx.app.mall.order.domain.vo.MallOrderLogisticsVo;

public interface MallOrderLogisticsService {

    MallOrderLogisticsVo queryForUser(Long userId, MallOrderIdBo bo);

    MallOrderLogisticsVo queryForAdmin(MallOrderIdBo bo);
}
