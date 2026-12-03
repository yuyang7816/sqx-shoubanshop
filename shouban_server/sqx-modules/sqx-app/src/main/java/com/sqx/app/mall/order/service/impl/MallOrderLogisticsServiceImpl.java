package com.sqx.app.mall.order.service.impl;

import com.alibaba.fastjson2.JSON;
import com.sqx.app.address.domain.entity.UserAddress;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.bo.MallOrderIdBo;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.mall.order.domain.vo.MallOrderLogisticsVo;
import com.sqx.app.mall.order.enums.MallOrderStatus;
import com.sqx.app.mall.order.service.MallOrderLogisticsService;
import com.sqx.app.mall.order.support.ExpressLogisticsQuerySupport;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Objects;

@Service
public class MallOrderLogisticsServiceImpl implements MallOrderLogisticsService {

    private static final int DELIVERY_EXPRESS = 1;

    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private ExpressLogisticsQuerySupport expressLogisticsQuerySupport;

    @Override
    public MallOrderLogisticsVo queryForUser(Long userId, MallOrderIdBo bo) {
        MallOrder order = requireOwnedOrder(userId, bo.getId());
        return buildLogistics(order);
    }

    @Override
    public MallOrderLogisticsVo queryForAdmin(MallOrderIdBo bo) {
        MallOrder order = requireOrder(bo.getId());
        return buildLogistics(order);
    }

    private MallOrderLogisticsVo buildLogistics(MallOrder order) {
        if (!Objects.equals(order.getDeliveryType(), DELIVERY_EXPRESS)) {
            throw new BizException(AppError.MALL_ORDER_LOGISTICS_NOT_AVAILABLE);
        }
        if (StringUtils.isBlank(order.getExpressCompany()) || StringUtils.isBlank(order.getExpressNo())) {
            throw new BizException(AppError.MALL_ORDER_LOGISTICS_NOT_AVAILABLE);
        }
        if (order.getStatus() == null || order.getStatus() < MallOrderStatus.SHIPPED.getCode()) {
            throw new BizException(AppError.MALL_ORDER_LOGISTICS_NOT_AVAILABLE);
        }

        boolean signed = Objects.equals(order.getStatus(), MallOrderStatus.COMPLETED.getCode());
        return expressLogisticsQuerySupport.buildLogistics(
                order.getOrderNo(),
                order.getExpressCompany(),
                order.getExpressNo(),
                resolveReceiverPhone(order.getAddressSnapshot()),
                signed,
                resolveStatusText(order.getStatus()),
                order.getShipTime(),
                order.getFinishTime()
        );
    }

    private String resolveReceiverPhone(String addressSnapshot) {
        if (StringUtils.isBlank(addressSnapshot)) {
            return null;
        }
        try {
            UserAddress address = JSON.parseObject(addressSnapshot, UserAddress.class);
            return address != null ? StringUtils.trimToNull(address.getPhone()) : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private String resolveStatusText(Integer status) {
        if (Objects.equals(status, MallOrderStatus.COMPLETED.getCode())) {
            return "已签收";
        }
        if (Objects.equals(status, MallOrderStatus.SHIPPED.getCode())) {
            return "运输中";
        }
        MallOrderStatus orderStatus = Arrays.stream(MallOrderStatus.values())
                .filter(item -> Objects.equals(item.getCode(), status))
                .findFirst()
                .orElse(null);
        return orderStatus != null ? orderStatus.getDesc() : "运输中";
    }

    private MallOrder requireOrder(Long orderId) {
        MallOrder order = iMallOrderService.getById(orderId);
        if (order == null) {
            throw new BizException(AppError.MALL_ORDER_NOT_FOUND);
        }
        return order;
    }

    private MallOrder requireOwnedOrder(Long userId, Long orderId) {
        MallOrder order = iMallOrderService.getById(orderId);
        if (order == null || !Objects.equals(order.getUserId(), userId)) {
            throw new BizException(AppError.MALL_ORDER_NOT_FOUND);
        }
        return order;
    }
}
