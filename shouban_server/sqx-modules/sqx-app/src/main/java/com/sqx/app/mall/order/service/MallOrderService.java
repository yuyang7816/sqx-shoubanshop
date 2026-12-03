package com.sqx.app.mall.order.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mall.order.domain.bo.MallOrderAdminPageBo;
import com.sqx.app.mall.order.domain.bo.MallOrderCreateBo;
import com.sqx.app.mall.order.domain.bo.MallOrderFreightPreviewBo;
import com.sqx.app.mall.order.domain.bo.MallOrderIdBo;
import com.sqx.app.mall.order.domain.bo.MallOrderPageBo;
import com.sqx.app.mall.order.domain.bo.MallOrderShipBo;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.mall.order.domain.vo.MallOrderFreightPreviewVo;
import com.sqx.app.mall.order.domain.vo.MallOrderVo;

public interface MallOrderService {
    MallOrderVo create(Long userId, MallOrderCreateBo bo);
    MallOrderFreightPreviewVo preview(Long userId, MallOrderFreightPreviewBo bo);
    IPage<MallOrderVo> page(Long userId, MallOrderPageBo bo);
    MallOrderVo info(Long userId, MallOrderIdBo bo);
    void cancel(Long userId, MallOrderIdBo bo);
    void confirm(Long userId, MallOrderIdBo bo);
    void remindShip(Long userId, MallOrderIdBo bo);
    MallOrder getByOrderNo(String orderNo);
    IPage<MallOrderVo> adminPage(MallOrderAdminPageBo bo);
    MallOrderVo adminInfo(MallOrderIdBo bo);
    void ship(MallOrderShipBo bo);
}
