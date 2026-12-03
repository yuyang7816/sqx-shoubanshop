package com.sqx.app.mall.order.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.address.domain.entity.UserAddress;
import com.sqx.app.address.service.UserAddressService;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.messages.support.AppInboxNotifier;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.pay.business.handler.MallOrderPayHandler;
import com.sqx.app.coin.support.PlusCoinFreightDeductResult;
import com.sqx.app.coin.support.PlusCoinFreightDeductSupport;
import com.sqx.app.coin.support.PlusCoinSpendSupport;
import com.sqx.app.coupon.domain.entity.UserCoupon;
import com.sqx.app.coupon.service.CouponService;
import com.sqx.app.mall.goods.domain.entity.MallGoods;
import com.sqx.app.mall.goods.service.MallGoodsService;
import com.sqx.app.mall.order.db.service.IMallOrderLogService;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.bo.MallOrderAdminPageBo;
import com.sqx.app.mall.order.domain.bo.MallOrderCreateBo;
import com.sqx.app.mall.order.domain.bo.MallOrderFreightPreviewBo;
import com.sqx.app.mall.order.domain.bo.MallOrderIdBo;
import com.sqx.app.mall.order.domain.bo.MallOrderPageBo;
import com.sqx.app.mall.order.domain.bo.MallOrderShipBo;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.mall.order.domain.entity.MallOrderLog;
import com.sqx.app.mall.order.domain.vo.MallOrderFreightPreviewVo;
import com.sqx.app.mall.order.domain.vo.MallOrderVo;
import com.sqx.app.mall.order.enums.MallOrderStatus;
import com.sqx.app.mall.order.refund.db.service.IMallRefundService;
import com.sqx.app.mall.order.refund.domain.entity.MallRefund;
import com.sqx.app.mall.order.refund.enums.MallRefundStatus;
import com.sqx.app.mall.order.service.MallOrderService;
import com.sqx.app.mall.order.support.MallOrderAmountCalculator;
import com.sqx.app.mall.order.support.MallOrderPlusCoinFreightSupport;
import com.sqx.app.mall.order.support.MallOrderRefundSupport;
import com.sqx.app.referral.user.service.ReferralUserCommissionService;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.common.redis.utils.ConfigUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MallOrderServiceImpl implements MallOrderService {

    private static final int DELIVERY_EXPRESS = 1;
    private static final int DELIVERY_CABINET = 2;

    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IMallOrderLogService iMallOrderLogService;
    @Resource
    private MallGoodsService mallGoodsService;
    @Resource
    private UserAddressService userAddressService;
    @Resource
    private CouponService couponService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IMallRefundService iMallRefundService;
    @Resource
    private MallOrderRefundSupport mallOrderRefundSupport;
    @Resource
    private AppInboxNotifier appInboxNotifier;
    @Resource
    private PlusCoinFreightDeductSupport plusCoinFreightDeductSupport;
    @Resource
    private PlusCoinSpendSupport plusCoinSpendSupport;
    @Resource
    private MallOrderPlusCoinFreightSupport mallOrderPlusCoinFreightSupport;
    @Resource
    private MallOrderPayHandler mallOrderPayHandler;
    @Resource
    private ReferralUserCommissionService referralUserCommissionService;

    @Override
    public MallOrderFreightPreviewVo preview(Long userId, MallOrderFreightPreviewBo bo) {
        OrderAmountContext ctx = buildOrderAmountContext(userId, bo.getGoodsId(), bo.getQuantity(),
                bo.getDeliveryType(), bo.getCouponId());
        PlusCoinFreightDeductResult previewResult = plusCoinFreightDeductSupport.preview(userId, ctx.getPayableBeforePlus());
        PlusCoinFreightDeductResult deductResult = plusCoinFreightDeductSupport.calculate(
                userId, ctx.getPayableBeforePlus(), Boolean.TRUE.equals(bo.getUsePlusCoin()));

        MallOrderFreightPreviewVo vo = new MallOrderFreightPreviewVo();
        vo.setGoodsAmount(ctx.getGoodsAmount());
        vo.setFreightAmount(ctx.getFreight());
        vo.setCouponAmount(ctx.getCouponAmount());
        vo.setMaxPlusCoinUsable(previewResult.getMaxPlusCoinUsable());
        vo.setMaxPlusCoinDeduct(previewResult.getMaxPlusCoinDeduct());
        vo.setPlusCoinUsed(deductResult.getPlusCoinUsed());
        vo.setPlusCoinDeduct(deductResult.getPlusCoinDeduct());
        vo.setEstimatedPayAmount(deductResult.getCashPayAmount());
        vo.setPlusCoinBalance(plusCoinSpendSupport.readBalance(userId));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MallOrderVo create(Long userId, MallOrderCreateBo bo) {
        OrderAmountContext ctx = buildOrderAmountContext(userId, bo.getGoodsId(), bo.getQuantity(),
                bo.getDeliveryType(), bo.getCouponId());
        if (ctx.getGoods().getStock() == null || ctx.getGoods().getStock() < ctx.getQuantity()) {
            throw new BizException(AppError.STOCK_NOT_ENOUGH);
        }

        PlusCoinFreightDeductResult deduct = plusCoinFreightDeductSupport.calculate(
                userId, ctx.getPayableBeforePlus(), Boolean.TRUE.equals(bo.getUsePlusCoin()));

        String addressSnapshot = null;
        if (Objects.equals(bo.getDeliveryType(), DELIVERY_EXPRESS)) {
            if (bo.getAddressId() == null) {
                throw new BizException("请选择收货地址");
            }
            UserAddress address = userAddressService.getOwnedAddress(userId, bo.getAddressId());
            addressSnapshot = JSON.toJSONString(address);
        }

        MallOrder order = new MallOrder();
        order.setOrderNo(GenUtil.genOrderNo());
        order.setUserId(userId);
        order.setGoodsId(ctx.getGoods().getId());
        order.setGoodsName(ctx.getGoods().getName());
        order.setGoodsImage(ctx.getGoods().getImageUrl());
        order.setPrice(ctx.getGoods().getPrice());
        order.setQuantity(ctx.getQuantity());
        order.setGoodsAmount(ctx.getGoodsAmount());
        order.setFreightAmount(ctx.getFreight());
        order.setCouponAmount(ctx.getCouponAmount());
        order.setPlusCoinUsed(BigDecimal.valueOf(deduct.getPlusCoinUsed()));
        order.setPlusCoinDeduct(deduct.getPlusCoinDeduct());
        order.setPayAmount(deduct.getCashPayAmount());
        order.setCouponId(bo.getCouponId());
        order.setDeliveryType(bo.getDeliveryType());
        order.setAddressSnapshot(addressSnapshot);
        order.setRemark(bo.getRemark());
        order.setStatus(MallOrderStatus.WAIT_PAY.getCode());
        iMallOrderService.save(order);
        saveLog(order, null, MallOrderStatus.WAIT_PAY.getCode(), "创建订单");

        if (deduct.getPlusCoinUsed() > 0) {
            plusCoinSpendSupport.consume(userId, BigDecimal.valueOf(deduct.getPlusCoinUsed()),
                    WelfareRewardGranter.BIZ_MALL_FREIGHT, order.getId(),
                    "商城订单PLUS币抵扣：" + order.getOrderNo());
        }

        boolean needPay = order.getPayAmount().compareTo(BigDecimal.ZERO) > 0;
        if (!needPay) {
            mallOrderPayHandler.onPaymentSuccess("plus_coin", order.getOrderNo(), "ZERO");
            order = iMallOrderService.getById(order.getId());
            MallOrderVo vo = toVo(order);
            vo.setNeedPay(false);
            return vo;
        }
        MallOrderVo vo = toVo(order);
        vo.setNeedPay(true);
        return vo;
    }

    @Override
    public IPage<MallOrderVo> page(Long userId, MallOrderPageBo bo) {
        Page<MallOrder> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<MallOrder> wrapper = new LambdaQueryWrapper<MallOrder>()
                .eq(MallOrder::getUserId, userId)
                .eq(bo.getStatus() != null, MallOrder::getStatus, bo.getStatus())
                .in(Boolean.TRUE.equals(bo.getAfterSale()), MallOrder::getStatus,
                        MallOrderStatus.AFTER_SALE.getCode(), MallOrderStatus.REFUNDED.getCode())
                .orderByDesc(MallOrder::getCreateTime);
        IPage<MallOrder> iPage = iMallOrderService.page(page, wrapper);
        List<MallOrderVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (MallOrder record : iPage.getRecords()) {
                voList.add(toVo(record));
            }
        }
        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public MallOrderVo info(Long userId, MallOrderIdBo bo) {
        MallOrder order = getOwnedOrder(userId, bo.getId());
        MallOrderVo vo = toVo(order);
        attachLatestRefund(vo, order.getId());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long userId, MallOrderIdBo bo) {
        MallOrder order = getOwnedOrder(userId, bo.getId());
        if (Objects.equals(order.getStatus(), MallOrderStatus.WAIT_PAY.getCode())) {
            mallOrderPlusCoinFreightSupport.refundIfNeeded(order, "取消未支付订单退回PLUS币");
            if (mallOrderRefundSupport.isPaidOrder(order)) {
                mallOrderRefundSupport.refundPaidOrder(order, "用户取消已支付订单");
                updateStatus(order, MallOrderStatus.REFUNDED.getCode(), "用户取消已支付订单");
            } else {
                updateStatus(order, MallOrderStatus.CANCELLED.getCode(), "用户取消");
            }
            return;
        }
        if (Objects.equals(order.getStatus(), MallOrderStatus.WAIT_SHIP.getCode())) {
            mallOrderRefundSupport.refundPaidOrder(order, "未发货用户取消订单");
            updateStatus(order, MallOrderStatus.REFUNDED.getCode(), "未发货用户取消订单");
            return;
        }
        throw new BizException(AppError.MALL_ORDER_STATUS_ERROR);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long userId, MallOrderIdBo bo) {
        MallOrder order = getOwnedOrder(userId, bo.getId());
        if (!Objects.equals(order.getStatus(), MallOrderStatus.SHIPPED.getCode())) {
            throw new BizException(AppError.MALL_ORDER_STATUS_ERROR);
        }
        order.setFinishTime(LocalDateTime.now());
        updateStatus(order, MallOrderStatus.COMPLETED.getCode(), "确认收货");
        try {
            referralUserCommissionService.saveUserCommission(order.getId());
        } catch (Exception e) {
            log.warn("确认收货后邀请分佣失败: orderId={}", order.getId(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remindShip(Long userId, MallOrderIdBo bo) {
        MallOrder order = getOwnedOrder(userId, bo.getId());
        if (!Objects.equals(order.getStatus(), MallOrderStatus.WAIT_SHIP.getCode())) {
            throw new BizException(AppError.MALL_ORDER_STATUS_ERROR);
        }
        if (!Objects.equals(order.getDeliveryType(), DELIVERY_EXPRESS)) {
            throw new BizException(AppError.MALL_ORDER_STATUS_ERROR);
        }
        int count = order.getShipRemindCount() == null ? 0 : order.getShipRemindCount();
        order.setShipRemindCount(count + 1);
        order.setShipRemindTime(LocalDateTime.now());
        iMallOrderService.updateById(order);
        saveLog(order, order.getStatus(), order.getStatus(), "用户提醒发货");
    }

    @Override
    public IPage<MallOrderVo> adminPage(MallOrderAdminPageBo bo) {
        Page<MallOrder> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<MallOrder> wrapper = new LambdaQueryWrapper<MallOrder>()
                .eq(StringUtils.isNotBlank(bo.getOrderNo()), MallOrder::getOrderNo, bo.getOrderNo())
                .like(StringUtils.isNotBlank(bo.getGoodsName()), MallOrder::getGoodsName, bo.getGoodsName())
                .eq(bo.getStatus() != null, MallOrder::getStatus, bo.getStatus())
                .eq(bo.getDeliveryType() != null, MallOrder::getDeliveryType, bo.getDeliveryType())
                .gt(Boolean.TRUE.equals(bo.getShipRemindOnly()), MallOrder::getShipRemindCount, 0);
        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            List<UserEntity> users = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                    .eq(UserEntity::getPhone, bo.getUserPhone().trim()));
            if (CollectionUtils.isEmpty(users)) {
                return PageUtil.copyPage(page, Collections.emptyList());
            }
            Set<Long> userIds = users.stream().map(UserEntity::getUserId).collect(Collectors.toSet());
            wrapper.in(MallOrder::getUserId, userIds);
        }
        if (Boolean.TRUE.equals(bo.getShipRemindOnly())) {
            wrapper.orderByDesc(MallOrder::getShipRemindTime).orderByDesc(MallOrder::getCreateTime);
        } else {
            wrapper.orderByDesc(MallOrder::getCreateTime);
        }
        IPage<MallOrder> iPage = iMallOrderService.page(page, wrapper);
        Map<Long, UserEntity> userMap = loadUserMap(iPage.getRecords());
        List<MallOrderVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (MallOrder record : iPage.getRecords()) {
                voList.add(toVo(record, userMap.get(record.getUserId())));
            }
        }
        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public MallOrderVo adminInfo(MallOrderIdBo bo) {
        MallOrder order = requireOrder(bo.getId());
        UserEntity user = iUserService.getById(order.getUserId());
        return toVo(order, user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ship(MallOrderShipBo bo) {
        MallOrder order = requireOrder(bo.getId());
        if (!Objects.equals(order.getDeliveryType(), DELIVERY_EXPRESS)) {
            throw new BizException(AppError.MALL_ORDER_STATUS_ERROR);
        }
        if (!Objects.equals(order.getStatus(), MallOrderStatus.WAIT_SHIP.getCode())) {
            throw new BizException(AppError.MALL_ORDER_STATUS_ERROR);
        }
        order.setExpressCompany(bo.getExpressCompany().trim());
        order.setExpressNo(bo.getExpressNo().trim());
        order.setShipTime(LocalDateTime.now());
        order.setShipRemindCount(0);
        order.setShipRemindTime(null);
        updateStatus(order, MallOrderStatus.SHIPPED.getCode(), "管理端发货");
        appInboxNotifier.notifyUser(
                order.getUserId(),
                "商城订单已发货",
                String.format("订单 %s 已发货，%s %s。", order.getOrderNo(),
                        order.getExpressCompany(), order.getExpressNo()),
                "/my/order/logistics?id=" + order.getId(),
                order.getId());
    }

    @Override
    public MallOrder getByOrderNo(String orderNo) {
        MallOrder order = iMallOrderService.getByOrderNo(orderNo);
        if (order == null) {
            throw new BizException(AppError.MALL_ORDER_NOT_FOUND);
        }
        return order;
    }

    private MallOrder requireOrder(Long orderId) {
        MallOrder order = iMallOrderService.getById(orderId);
        if (order == null) {
            throw new BizException(AppError.MALL_ORDER_NOT_FOUND);
        }
        return order;
    }

    private Map<Long, UserEntity> loadUserMap(List<MallOrder> orders) {
        if (CollectionUtils.isEmpty(orders)) {
            return new HashMap<>();
        }
        Set<Long> userIds = orders.stream().map(MallOrder::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return new HashMap<>();
        }
        List<UserEntity> users = iUserService.listByIds(userIds);
        Map<Long, UserEntity> userMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(users)) {
            for (UserEntity user : users) {
                userMap.put(user.getUserId(), user);
            }
        }
        return userMap;
    }

    private MallOrder getOwnedOrder(Long userId, Long orderId) {
        MallOrder order = iMallOrderService.getById(orderId);
        if (order == null || !Objects.equals(order.getUserId(), userId)) {
            throw new BizException(AppError.MALL_ORDER_NOT_FOUND);
        }
        return order;
    }

    private void updateStatus(MallOrder order, int toStatus, String remark) {
        int from = order.getStatus();
        order.setStatus(toStatus);
        iMallOrderService.updateById(order);
        saveLog(order, from, toStatus, remark);
    }

    private void saveLog(MallOrder order, Integer fromStatus, int toStatus, String remark) {
        MallOrderLog logEntry = new MallOrderLog();
        logEntry.setOrderId(order.getId());
        logEntry.setOrderNo(order.getOrderNo());
        logEntry.setFromStatus(fromStatus);
        logEntry.setToStatus(toStatus);
        logEntry.setRemark(remark);
        iMallOrderLogService.save(logEntry);
    }

    private BigDecimal calcFreight(MallGoods goods, BigDecimal goodsAmount, Integer deliveryType) {
        if (Objects.equals(deliveryType, DELIVERY_CABINET)) {
            return BigDecimal.ZERO;
        }
        BigDecimal globalBase = getConfigDecimal("mall_freight_base", MallOrderAmountCalculator.DEFAULT_FREIGHT_BASE);
        BigDecimal globalThreshold = getConfigDecimal("mall_freight_free_amount", MallOrderAmountCalculator.DEFAULT_FREE_SHIPPING_THRESHOLD);
        BigDecimal base = goods.getFreightBase() != null ? goods.getFreightBase() : globalBase;
        BigDecimal threshold = goods.getFreightFreeAmount() != null ? goods.getFreightFreeAmount() : globalThreshold;
        return MallOrderAmountCalculator.calcFreight(goodsAmount, base, threshold);
    }

    private BigDecimal getConfigDecimal(String key, BigDecimal defaultValue) {
        try {
            String val = ConfigUtil.getConfigValueOrDefault(key);
            return val == null ? defaultValue : new BigDecimal(val);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private OrderAmountContext buildOrderAmountContext(Long userId,
                                                       Long goodsId,
                                                       Integer quantity,
                                                       Integer deliveryType,
                                                       Long couponId) {
        MallGoods goods = mallGoodsService.getOnShelfGoods(goodsId);
        int safeQuantity = quantity == null ? 1 : quantity;
        BigDecimal goodsAmount = goods.getPrice().multiply(BigDecimal.valueOf(safeQuantity));
        UserCoupon coupon = couponService.validateForOrder(userId, couponId, goodsAmount);
        BigDecimal couponAmount = coupon == null ? BigDecimal.ZERO : coupon.getAmount();
        BigDecimal freight = calcFreight(goods, goodsAmount, deliveryType);
        BigDecimal payableBeforePlus = MallOrderAmountCalculator.calcPayAmount(goodsAmount, freight, couponAmount);
        return new OrderAmountContext(goods, safeQuantity, goodsAmount, freight, couponAmount, payableBeforePlus);
    }

    private static final class OrderAmountContext {
        private final MallGoods goods;
        private final int quantity;
        private final BigDecimal goodsAmount;
        private final BigDecimal freight;
        private final BigDecimal couponAmount;
        private final BigDecimal payableBeforePlus;

        private OrderAmountContext(MallGoods goods,
                                   int quantity,
                                   BigDecimal goodsAmount,
                                   BigDecimal freight,
                                   BigDecimal couponAmount,
                                   BigDecimal payableBeforePlus) {
            this.goods = goods;
            this.quantity = quantity;
            this.goodsAmount = goodsAmount;
            this.freight = freight;
            this.couponAmount = couponAmount;
            this.payableBeforePlus = payableBeforePlus;
        }

        private MallGoods getGoods() {
            return goods;
        }

        private int getQuantity() {
            return quantity;
        }

        private BigDecimal getGoodsAmount() {
            return goodsAmount;
        }

        private BigDecimal getFreight() {
            return freight;
        }

        private BigDecimal getCouponAmount() {
            return couponAmount;
        }

        private BigDecimal getPayableBeforePlus() {
            return payableBeforePlus;
        }
    }

    private MallOrderVo toVo(MallOrder order) {
        return toVo(order, null);
    }

    private MallOrderVo toVo(MallOrder order, UserEntity user) {
        MallOrderVo vo = new MallOrderVo();
        BeanUtils.copyProperties(order, vo);
        if (user != null) {
            vo.setUserName(user.getUserName());
            vo.setUserPhone(user.getPhone());
        }
        return vo;
    }

    private void attachLatestRefund(MallOrderVo vo, Long orderId) {
        MallRefund refund = iMallRefundService.getOne(new LambdaQueryWrapper<MallRefund>()
                .eq(MallRefund::getOrderId, orderId)
                .orderByDesc(MallRefund::getId)
                .last("LIMIT 1"));
        if (refund == null) {
            return;
        }
        vo.setRefundId(refund.getId());
        vo.setRefundStatus(refund.getStatus());
        vo.setRefundStatusText(MallRefundStatus.descOf(refund.getStatus()));
        vo.setRefundReason(refund.getReason());
        vo.setRefundAuditRemark(refund.getAuditRemark());
        vo.setRefundAuditTime(refund.getAuditTime());
    }
}
