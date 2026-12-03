package com.sqx.app.mall.order.refund.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.mall.order.db.service.IMallOrderLogService;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.mall.order.domain.entity.MallOrderLog;
import com.sqx.app.mall.order.enums.MallOrderStatus;
import com.sqx.app.mall.order.refund.db.service.IMallRefundService;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundAdminPageBo;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundApplyBo;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundAuditBo;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundInfoBo;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundPageBo;
import com.sqx.app.mall.order.refund.domain.entity.MallRefund;
import com.sqx.app.mall.order.refund.domain.vo.MallRefundVo;
import com.sqx.app.mall.order.refund.enums.MallRefundStatus;
import com.sqx.app.mall.order.refund.service.MallRefundService;
import com.sqx.app.mall.order.support.MallOrderRefundSupport;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MallRefundServiceImpl implements MallRefundService {

    private static final Set<Integer> APPLY_ALLOWED_ORDER_STATUS = new HashSet<>();

    static {
        APPLY_ALLOWED_ORDER_STATUS.add(MallOrderStatus.SHIPPED.getCode());
    }

    @Resource
    private IMallRefundService iMallRefundService;
    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IMallOrderLogService iMallOrderLogService;
    @Resource
    private IUserService iUserService;
    @Resource
    private MallOrderRefundSupport mallOrderRefundSupport;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MallRefundVo apply(Long userId, MallRefundApplyBo bo) {
        MallOrder order = getOwnedOrder(userId, bo.getOrderId());
        if (!APPLY_ALLOWED_ORDER_STATUS.contains(order.getStatus())) {
            if (Objects.equals(order.getStatus(), MallOrderStatus.COMPLETED.getCode())) {
                throw new BizException(AppError.MALL_REFUND_COMPLETED_NOT_ALLOWED);
            }
            if (Objects.equals(order.getStatus(), MallOrderStatus.WAIT_SHIP.getCode())) {
                throw new BizException(AppError.MALL_REFUND_UNSHIPPED_USE_CANCEL);
            }
            throw new BizException(AppError.MALL_REFUND_ORDER_NOT_ALLOWED);
        }
        ensureCanApplyRefund(order.getId());

        MallRefund refund = new MallRefund();
        refund.setRefundNo("RF" + GenUtil.genOrderNo());
        refund.setOrderId(order.getId());
        refund.setOrderNo(order.getOrderNo());
        refund.setUserId(userId);
        refund.setGoodsName(order.getGoodsName());
        refund.setRefundAmount(order.getPayAmount());
        refund.setReason(bo.getReason().trim());
        refund.setDescription(StringUtils.trimToNull(bo.getDescription()));
        if (CollectionUtils.isNotEmpty(bo.getImageUrls())) {
            refund.setImageUrls(JSON.toJSONString(bo.getImageUrls()));
        }
        refund.setOrderStatusBefore(order.getStatus());
        refund.setStatus(MallRefundStatus.PENDING.getCode());
        iMallRefundService.save(refund);
        updateOrderStatus(order, MallOrderStatus.AFTER_SALE.getCode(), "用户申请售后");
        return toVo(refund, null);
    }

    @Override
    public IPage<MallRefundVo> page(Long userId, MallRefundPageBo bo) {
        Page<MallRefund> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<MallRefund> wrapper = new LambdaQueryWrapper<MallRefund>()
                .eq(MallRefund::getUserId, userId)
                .eq(bo.getStatus() != null, MallRefund::getStatus, bo.getStatus())
                .orderByDesc(MallRefund::getCreateTime);
        IPage<MallRefund> iPage = iMallRefundService.page(page, wrapper);
        List<MallRefundVo> voList = iPage.getRecords().stream()
                .map(record -> toVo(record, null))
                .collect(Collectors.toList());
        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public MallRefundVo info(Long userId, MallRefundInfoBo bo) {
        MallRefund refund = getOwnedRefund(userId, bo.getId());
        return toVo(refund, null);
    }

    @Override
    public IPage<MallRefundVo> adminPage(MallRefundAdminPageBo bo) {
        Page<MallRefund> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        String refundNo = StringUtils.trimToNull(bo.getRefundNo());
        String orderNo = StringUtils.trimToNull(bo.getOrderNo());
        String goodsName = StringUtils.trimToNull(bo.getGoodsName());
        String userPhone = StringUtils.trimToNull(bo.getUserPhone());
        LambdaQueryWrapper<MallRefund> wrapper = new LambdaQueryWrapper<MallRefund>()
                .eq(refundNo != null, MallRefund::getRefundNo, refundNo)
                .eq(orderNo != null, MallRefund::getOrderNo, orderNo)
                .like(goodsName != null, MallRefund::getGoodsName, goodsName)
                .eq(bo.getStatus() != null, MallRefund::getStatus, bo.getStatus())
                .orderByDesc(MallRefund::getCreateTime);
        if (userPhone != null) {
            List<UserEntity> users = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                    .eq(UserEntity::getPhone, userPhone));
            if (CollectionUtils.isEmpty(users)) {
                return PageUtil.copyPage(page, Collections.emptyList());
            }
            Set<Long> userIds = users.stream().map(UserEntity::getUserId).collect(Collectors.toSet());
            wrapper.in(MallRefund::getUserId, userIds);
        }
        IPage<MallRefund> iPage = iMallRefundService.page(page, wrapper);
        Map<Long, UserEntity> userMap = loadUserMap(iPage.getRecords());
        List<MallRefundVo> voList = iPage.getRecords().stream()
                .map(record -> toVo(record, userMap.get(record.getUserId())))
                .collect(Collectors.toList());
        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public MallRefundVo adminInfo(MallRefundInfoBo bo) {
        MallRefund refund = requireRefund(bo.getId());
        UserEntity user = iUserService.getById(refund.getUserId());
        return toVo(refund, user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(MallRefundAuditBo bo) {
        MallRefund refund = requireRefund(bo.getId());
        if (!Objects.equals(refund.getStatus(), MallRefundStatus.PENDING.getCode())) {
            throw new BizException(AppError.MALL_REFUND_STATUS_ERROR);
        }
        MallOrder order = requireOrder(refund.getOrderId());
        LocalDateTime now = LocalDateTime.now();
        refund.setAuditRemark(StringUtils.trimToNull(bo.getAuditRemark()));
        refund.setAuditTime(now);

        if (Boolean.TRUE.equals(bo.getPass())) {
            refund.setStatus(MallRefundStatus.REFUNDED.getCode());
            refund.setRefundTime(now);
            String refundRemark = "管理端同意售后退款（请自行联系快递拦截包裹）";
            mallOrderRefundSupport.refundPaidOrder(order, refundRemark);
            updateOrderStatus(order, MallOrderStatus.REFUNDED.getCode(), refundRemark);
        } else {
            refund.setStatus(MallRefundStatus.REJECTED.getCode());
            Integer restoreStatus = refund.getOrderStatusBefore() == null
                    ? MallOrderStatus.SHIPPED.getCode()
                    : refund.getOrderStatusBefore();
            updateOrderStatus(order, restoreStatus, "管理端拒绝售后申请，订单继续正常流程");
        }
        iMallRefundService.updateById(refund);
    }

    private void ensureCanApplyRefund(Long orderId) {
        MallRefund latest = iMallRefundService.getOne(new LambdaQueryWrapper<MallRefund>()
                .eq(MallRefund::getOrderId, orderId)
                .orderByDesc(MallRefund::getId)
                .last("LIMIT 1"));
        if (latest == null) {
            return;
        }
        if (Objects.equals(latest.getStatus(), MallRefundStatus.PENDING.getCode())) {
            throw new BizException(AppError.MALL_REFUND_ALREADY_EXISTS);
        }
        if (Objects.equals(latest.getStatus(), MallRefundStatus.REJECTED.getCode())) {
            throw new BizException(AppError.MALL_REFUND_REJECTED_NO_REAPPLY);
        }
        if (Objects.equals(latest.getStatus(), MallRefundStatus.REFUNDED.getCode())) {
            throw new BizException(AppError.MALL_REFUND_ORDER_NOT_ALLOWED);
        }
    }

    private MallOrder getOwnedOrder(Long userId, Long orderId) {
        MallOrder order = iMallOrderService.getById(orderId);
        if (order == null || !Objects.equals(order.getUserId(), userId)) {
            throw new BizException(AppError.MALL_ORDER_NOT_FOUND);
        }
        return order;
    }

    private MallRefund getOwnedRefund(Long userId, Long refundId) {
        MallRefund refund = iMallRefundService.getById(refundId);
        if (refund == null || !Objects.equals(refund.getUserId(), userId)) {
            throw new BizException(AppError.MALL_REFUND_NOT_FOUND);
        }
        return refund;
    }

    private MallRefund requireRefund(Long id) {
        MallRefund refund = iMallRefundService.getById(id);
        if (refund == null) {
            throw new BizException(AppError.MALL_REFUND_NOT_FOUND);
        }
        return refund;
    }

    private MallOrder requireOrder(Long orderId) {
        MallOrder order = iMallOrderService.getById(orderId);
        if (order == null) {
            throw new BizException(AppError.MALL_ORDER_NOT_FOUND);
        }
        return order;
    }

    private void updateOrderStatus(MallOrder order, int toStatus, String remark) {
        int fromStatus = order.getStatus();
        order.setStatus(toStatus);
        iMallOrderService.updateById(order);
        MallOrderLog log = new MallOrderLog();
        log.setOrderId(order.getId());
        log.setOrderNo(order.getOrderNo());
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setRemark(remark);
        iMallOrderLogService.save(log);
    }

    private Map<Long, UserEntity> loadUserMap(List<MallRefund> records) {
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyMap();
        }
        Set<Long> userIds = records.stream().map(MallRefund::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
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

    private MallRefundVo toVo(MallRefund refund, UserEntity user) {
        MallRefundVo vo = new MallRefundVo();
        vo.setId(refund.getId());
        vo.setRefundNo(refund.getRefundNo());
        vo.setOrderId(refund.getOrderId());
        vo.setOrderNo(refund.getOrderNo());
        vo.setUserId(refund.getUserId());
        vo.setGoodsName(refund.getGoodsName());
        vo.setRefundAmount(refund.getRefundAmount());
        vo.setAmount(refund.getRefundAmount());
        vo.setReason(refund.getReason());
        vo.setDescription(refund.getDescription());
        vo.setOrderStatusBefore(refund.getOrderStatusBefore());
        vo.setOrderStatusBeforeText(MallOrderStatus.descOf(refund.getOrderStatusBefore()));
        vo.setAutoProcessed(isAutoProcessed(refund));
        vo.setNeedAdminAudit(isNeedAdminAudit(refund));
        vo.setStatus(refund.getStatus());
        vo.setStatusText(MallRefundStatus.descOf(refund.getStatus()));
        vo.setAuditRemark(refund.getAuditRemark());
        vo.setAuditTime(refund.getAuditTime());
        vo.setRefundTime(refund.getRefundTime());
        vo.setCreateTime(refund.getCreateTime());
        if (StringUtils.isNotBlank(refund.getImageUrls())) {
            try {
                vo.setImageUrls(JSON.parseArray(refund.getImageUrls(), String.class));
            } catch (Exception e) {
                vo.setImageUrls(new ArrayList<>());
            }
        } else {
            vo.setImageUrls(Collections.emptyList());
        }
        if (user != null) {
            vo.setUserName(user.getUserName());
            vo.setUserPhone(user.getPhone());
        }
        fillOrderSummary(vo, refund.getOrderId());
        return vo;
    }

    private void fillOrderSummary(MallRefundVo vo, Long orderId) {
        if (orderId == null) {
            vo.setCanViewLogistics(false);
            return;
        }
        MallOrder order = iMallOrderService.getById(orderId);
        if (order == null) {
            vo.setCanViewLogistics(false);
            return;
        }
        vo.setGoodsImage(order.getGoodsImage());
        vo.setPrice(order.getPrice());
        vo.setQuantity(order.getQuantity());
        vo.setGoodsAmount(order.getGoodsAmount());
        vo.setFreightAmount(order.getFreightAmount());
        vo.setCouponAmount(order.getCouponAmount());
        vo.setPayAmount(order.getPayAmount());
        vo.setDeliveryType(order.getDeliveryType());
        vo.setAddressSnapshot(order.getAddressSnapshot());
        vo.setExpressCompany(order.getExpressCompany());
        vo.setExpressNo(order.getExpressNo());
        vo.setOrderStatus(order.getStatus());
        vo.setOrderStatusText(MallOrderStatus.descOf(order.getStatus()));
        vo.setPayType(order.getPayType());
        vo.setPayTime(order.getPayTime());
        vo.setShipTime(order.getShipTime());
        vo.setCanViewLogistics(canViewOrderLogistics(order));
    }

    private boolean canViewOrderLogistics(MallOrder order) {
        if (order == null || order.getStatus() == null) {
            return false;
        }
        if (order.getStatus() < MallOrderStatus.SHIPPED.getCode()) {
            return false;
        }
        return StringUtils.isNotBlank(order.getExpressCompany()) && StringUtils.isNotBlank(order.getExpressNo());
    }

    private boolean isAutoProcessed(MallRefund refund) {
        return Objects.equals(refund.getOrderStatusBefore(), MallOrderStatus.WAIT_SHIP.getCode())
                && Objects.equals(refund.getStatus(), MallRefundStatus.REFUNDED.getCode());
    }

    private boolean isNeedAdminAudit(MallRefund refund) {
        if (!Objects.equals(refund.getStatus(), MallRefundStatus.PENDING.getCode())) {
            return false;
        }
        return Objects.equals(refund.getOrderStatusBefore(), MallOrderStatus.SHIPPED.getCode());
    }
}
