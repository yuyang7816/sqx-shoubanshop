package com.sqx.app.cabinet.delivery.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.address.domain.entity.UserAddress;
import com.sqx.app.address.service.UserAddressService;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.base.messages.support.AppInboxNotifier;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.cabinet.bag.db.service.ICabinetItemService;
import com.sqx.app.cabinet.bag.domain.entity.CabinetItem;
import com.sqx.app.cabinet.delivery.db.service.IDeliveryApplyService;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyAdminPageBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyInfoBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyPageBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyShipBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryPayFreightBo;
import com.sqx.app.cabinet.delivery.domain.entity.DeliveryApply;
import com.sqx.app.cabinet.delivery.domain.vo.DeliveryApplyItemVo;
import com.sqx.app.cabinet.delivery.domain.vo.DeliveryApplyVo;
import com.sqx.app.cabinet.delivery.domain.vo.DeliveryPayFreightVo;
import com.sqx.app.cabinet.delivery.service.DeliveryService;
import com.sqx.app.cabinet.delivery.support.DeliveryFreightCalculator;
import com.sqx.app.cabinet.delivery.support.DeliveryFreightRefundSupport;
import com.sqx.app.coin.support.PlusCoinFreightDeductResult;
import com.sqx.app.coin.support.PlusCoinFreightDeductSupport;
import com.sqx.app.coin.support.PlusCoinSpendSupport;
import com.sqx.app.coupon.domain.entity.UserCoupon;
import com.sqx.app.coupon.service.CouponService;
import com.sqx.app.mall.order.support.MallOrderAmountCalculator;
import com.sqx.app.mall.order.domain.vo.MallOrderLogisticsVo;
import com.sqx.app.mall.order.support.ExpressLogisticsQuerySupport;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.common.redis.utils.ConfigUtil;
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
public class DeliveryServiceImpl implements DeliveryService {

    private static final int CABINET_STATUS_IN_BAG = 0;
    private static final int CABINET_STATUS_APPLIED = 1;
    private static final int CABINET_STATUS_SHIPPED = 3;
    private static final int APPLY_STATUS_PENDING = 0;
    private static final int APPLY_STATUS_SHIPPED = 1;
    private static final int APPLY_STATUS_COMPLETED = 2;
    private static final int APPLY_STATUS_CANCELLED = 3;

    @Resource
    private ICabinetItemService iCabinetItemService;
    @Resource
    private IDeliveryApplyService iDeliveryApplyService;
    @Resource
    private UserAddressService userAddressService;
    @Resource
    private IUserService iUserService;
    @Resource
    private ExpressLogisticsQuerySupport expressLogisticsQuerySupport;
    @Resource
    private PlusCoinFreightDeductSupport plusCoinFreightDeductSupport;
    @Resource
    private PlusCoinSpendSupport plusCoinSpendSupport;
    @Resource
    private AppInboxNotifier appInboxNotifier;
    @Resource
    private DeliveryFreightRefundSupport deliveryFreightRefundSupport;
    @Resource
    private CouponService couponService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeliveryApplyVo apply(Long userId, DeliveryApplyBo bo) {
        if (bo == null || CollectionUtils.isEmpty(bo.getItemIds())) {
            throw new BizException(AppError.CABINET_ITEM_NOT_FOUND);
        }
        List<Long> itemIds = bo.getItemIds().stream().distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(itemIds)) {
            throw new BizException(AppError.CABINET_ITEM_NOT_FOUND);
        }

        List<CabinetItem> items = iCabinetItemService.listByIds(itemIds);
        if (items.size() != itemIds.size()) {
            throw new BizException(AppError.CABINET_ITEM_NOT_FOUND);
        }
        for (CabinetItem item : items) {
            if (!Objects.equals(item.getUserId(), userId)) {
                throw new BizException(AppError.CABINET_ITEM_NOT_FOUND);
            }
            if (!Objects.equals(item.getStatus(), CABINET_STATUS_IN_BAG)) {
                throw new BizException(AppError.CABINET_ITEM_STATUS_ERROR);
            }
        }
        assertItemsNotInPendingApply(userId, itemIds);

        UserAddress address = userAddressService.getOwnedAddress(userId, bo.getAddressId());
        BigDecimal baseFreight = readConfigDecimal("cabinet_freight_base", DeliveryFreightCalculator.DEFAULT_FREIGHT_BASE);
        int freeCount = readConfigInt("cabinet_freight_free_count", DeliveryFreightCalculator.DEFAULT_FREE_COUNT);
        BigDecimal freight = DeliveryFreightCalculator.calcFreight(items.size(), baseFreight, freeCount);

        DeliveryApply apply = new DeliveryApply();
        apply.setUserId(userId);
        apply.setApplyNo(GenUtil.genOrderNo());
        apply.setItemIds(JSON.toJSONString(itemIds));
        apply.setItemCount(items.size());
        apply.setFreightAmount(freight);
        apply.setAddressSnapshot(JSON.toJSONString(address));
        apply.setStatus(APPLY_STATUS_PENDING);
        apply.setFreightPaid(freight.compareTo(BigDecimal.ZERO) <= 0 ? 1 : 0);
        iDeliveryApplyService.save(apply);

        markItemsApplied(itemIds);

        return toVo(apply, needPayFreight(apply));
    }

    @Override
    public IPage<DeliveryApplyVo> page(Long userId, DeliveryApplyPageBo bo) {
        Page<DeliveryApply> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        IPage<DeliveryApply> iPage = iDeliveryApplyService.page(page, new LambdaQueryWrapper<DeliveryApply>()
                .eq(DeliveryApply::getUserId, userId)
                .orderByDesc(DeliveryApply::getCreateTime));
        List<DeliveryApplyVo> voList = iPage.getRecords().stream()
                .map(apply -> toVo(apply, needPayFreight(apply)))
                .collect(Collectors.toList());
        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public DeliveryApplyVo info(Long userId, DeliveryApplyInfoBo bo) {
        DeliveryApply apply = getOwnedApply(userId, bo.getId());
        DeliveryApplyVo vo = toVo(apply, needPayFreight(apply));
        vo.setItems(loadApplyItems(apply.getItemIds()));
        return vo;
    }

    @Override
    public DeliveryPayFreightVo freightPreview(Long userId, DeliveryPayFreightBo bo) {
        DeliveryApply apply = getOwnedApply(userId, bo.getId());
        validateFreightPayable(apply);
        FreightPayContext ctx = buildFreightPayContext(userId, apply, bo);
        DeliveryPayFreightVo vo = buildPayFreightVo(apply, ctx.preview, ctx.deduct);
        vo.setCouponAmount(ctx.couponAmount);
        vo.setNeedPay(ctx.deduct.getCashPayAmount().compareTo(BigDecimal.ZERO) > 0);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeliveryPayFreightVo payFreight(Long userId, DeliveryPayFreightBo bo) {
        DeliveryApply apply = getOwnedApply(userId, bo.getId());
        validateFreightPayable(apply);

        PlusCoinFreightDeductResult deduct;
        BigDecimal couponAmount = BigDecimal.ZERO;
        if (hasFreightDeductApplied(apply)) {
            deduct = toDeductResult(apply);
            couponAmount = apply.getCouponAmount() == null ? BigDecimal.ZERO : apply.getCouponAmount();
        } else {
            FreightPayContext ctx = buildFreightPayContext(userId, apply, bo);
            deduct = ctx.deduct;
            couponAmount = ctx.couponAmount;
            if (ctx.usePlusCoin && deduct.getPlusCoinUsed() > 0) {
                plusCoinSpendSupport.consume(userId, BigDecimal.valueOf(deduct.getPlusCoinUsed()),
                        WelfareRewardGranter.BIZ_DELIVERY_FREIGHT, apply.getId(),
                        "发货运费抵扣：" + apply.getApplyNo());
            }
            apply.setCouponId(ctx.couponId);
            apply.setCouponAmount(couponAmount);
            apply.setPlusCoinUsed(BigDecimal.valueOf(deduct.getPlusCoinUsed()));
            apply.setPlusCoinDeduct(deduct.getPlusCoinDeduct());
            apply.setCashPayAmount(deduct.getCashPayAmount());
            iDeliveryApplyService.updateById(apply);
        }

        DeliveryPayFreightVo vo = buildPayFreightVo(apply,
                plusCoinFreightDeductSupport.preview(userId, calcCashBaseAfterCoupon(apply.getFreightAmount(), couponAmount)),
                deduct);
        vo.setCouponAmount(couponAmount);
        boolean needPay = deduct.getCashPayAmount().compareTo(BigDecimal.ZERO) > 0;
        vo.setNeedPay(needPay);
        if (!needPay) {
            redeemFreightCouponIfNeeded(apply);
            markFreightPaid(apply);
        }
        return vo;
    }

    @Override
    public MallOrderLogisticsVo logistics(Long userId, DeliveryApplyInfoBo bo) {
        DeliveryApply apply = getOwnedApply(userId, bo.getId());
        return buildLogistics(apply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long userId, DeliveryApplyInfoBo bo) {
        DeliveryApply apply = getOwnedApply(userId, bo.getId());
        if (!canCancel(apply)) {
            throw new BizException(AppError.DELIVERY_APPLY_CANNOT_CANCEL);
        }
        deliveryFreightRefundSupport.refundFreight(apply, "用户取消发货申请");
        List<Long> itemIds = parseItemIds(apply.getItemIds());
        if (CollectionUtils.isNotEmpty(itemIds)) {
            iCabinetItemService.update(new LambdaUpdateWrapper<CabinetItem>()
                    .in(CabinetItem::getId, itemIds)
                    .eq(CabinetItem::getUserId, userId)
                    .eq(CabinetItem::getStatus, CABINET_STATUS_APPLIED)
                    .set(CabinetItem::getStatus, CABINET_STATUS_IN_BAG));
        }
        apply.setStatus(APPLY_STATUS_CANCELLED);
        apply.setFreightPaid(0);
        iDeliveryApplyService.updateById(apply);
    }

    @Override
    public MallOrderLogisticsVo adminLogistics(DeliveryApplyInfoBo bo) {
        DeliveryApply apply = requireApply(bo.getId());
        return buildLogistics(apply);
    }

    private MallOrderLogisticsVo buildLogistics(DeliveryApply apply) {
        if (StringUtils.isBlank(apply.getExpressCompany()) || StringUtils.isBlank(apply.getExpressNo())) {
            throw new BizException(AppError.MALL_ORDER_LOGISTICS_NOT_AVAILABLE);
        }
        if (apply.getStatus() == null || apply.getStatus() < APPLY_STATUS_SHIPPED) {
            throw new BizException(AppError.MALL_ORDER_LOGISTICS_NOT_AVAILABLE);
        }
        boolean signed = Objects.equals(apply.getStatus(), APPLY_STATUS_COMPLETED);
        String statusText = signed ? "已签收" : "运输中";
        return expressLogisticsQuerySupport.buildLogistics(
                apply.getApplyNo(),
                apply.getExpressCompany(),
                apply.getExpressNo(),
                resolveReceiverPhone(apply.getAddressSnapshot()),
                signed,
                statusText,
                apply.getShipTime(),
                signed ? apply.getShipTime() : null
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

    @Override
    public IPage<DeliveryApplyVo> adminPage(DeliveryApplyAdminPageBo bo) {
        Page<DeliveryApply> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<DeliveryApply> wrapper = new LambdaQueryWrapper<DeliveryApply>()
                .eq(StringUtils.isNotBlank(bo.getApplyNo()), DeliveryApply::getApplyNo, bo.getApplyNo())
                .eq(bo.getStatus() != null, DeliveryApply::getStatus, bo.getStatus())
                .orderByDesc(DeliveryApply::getCreateTime);
        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            List<UserEntity> users = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                    .eq(UserEntity::getPhone, bo.getUserPhone().trim()));
            if (CollectionUtils.isEmpty(users)) {
                return PageUtil.copyPage(page, Collections.emptyList());
            }
            Set<Long> userIds = users.stream().map(UserEntity::getUserId).collect(Collectors.toSet());
            wrapper.in(DeliveryApply::getUserId, userIds);
        }
        IPage<DeliveryApply> iPage = iDeliveryApplyService.page(page, wrapper);
        Map<Long, UserEntity> userMap = loadUserMap(iPage.getRecords());
        List<DeliveryApplyVo> voList = iPage.getRecords().stream()
                .map(apply -> toAdminVo(apply, userMap.get(apply.getUserId()), false))
                .collect(Collectors.toList());
        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public DeliveryApplyVo adminInfo(DeliveryApplyInfoBo bo) {
        DeliveryApply apply = requireApply(bo.getId());
        UserEntity user = iUserService.getById(apply.getUserId());
        return toAdminVo(apply, user, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ship(DeliveryApplyShipBo bo) {
        if (bo == null || bo.getId() == null) {
            throw new BizException(AppError.DELIVERY_APPLY_NOT_FOUND);
        }
        if (StringUtils.isBlank(bo.getExpressCompany()) || StringUtils.isBlank(bo.getExpressNo())) {
            throw new BizException(AppError.DELIVERY_APPLY_NOT_READY);
        }
        DeliveryApply apply = requireApply(bo.getId());
        if (!Objects.equals(apply.getStatus(), APPLY_STATUS_PENDING)) {
            throw new BizException(AppError.DELIVERY_APPLY_STATUS_ERROR);
        }
        if (!isReadyToShip(apply)) {
            throw new BizException(AppError.DELIVERY_APPLY_NOT_READY);
        }
        List<Long> itemIds = parseItemIds(apply.getItemIds());
        boolean updated = iCabinetItemService.update(new LambdaUpdateWrapper<CabinetItem>()
                .in(CabinetItem::getId, itemIds)
                .eq(CabinetItem::getStatus, CABINET_STATUS_APPLIED)
                .set(CabinetItem::getStatus, CABINET_STATUS_SHIPPED));
        if (!updated) {
            throw new BizException(AppError.CABINET_ITEM_STATUS_ERROR);
        }
        apply.setExpressCompany(bo.getExpressCompany().trim());
        apply.setExpressNo(bo.getExpressNo().trim());
        apply.setShipTime(LocalDateTime.now());
        apply.setStatus(APPLY_STATUS_SHIPPED);
        iDeliveryApplyService.updateById(apply);
        appInboxNotifier.notifyUser(
                apply.getUserId(),
                "赏品发货通知",
                String.format("发货申请 %s 已发出，%s %s。", apply.getApplyNo(),
                        apply.getExpressCompany(), apply.getExpressNo()),
                "/my/order/logistics?id=" + apply.getId() + "&type=delivery",
                apply.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirmFreightPaid(String applyNo) {
        DeliveryApply apply = iDeliveryApplyService.getByApplyNo(applyNo);
        if (apply == null) {
            return;
        }
        redeemFreightCouponIfNeeded(apply);
        markFreightPaid(apply);
    }

    private void markFreightPaid(DeliveryApply apply) {
        if (apply == null || Objects.equals(apply.getFreightPaid(), 1)) {
            return;
        }
        apply.setFreightPaid(1);
        iDeliveryApplyService.updateById(apply);
        // 申请发货时已标记「已申请」；此处仅兼容旧数据，不再强校验状态以免误报 10302
        List<Long> itemIds = parseItemIds(apply.getItemIds());
        if (CollectionUtils.isNotEmpty(itemIds)) {
            iCabinetItemService.update(new LambdaUpdateWrapper<CabinetItem>()
                    .in(CabinetItem::getId, itemIds)
                    .eq(CabinetItem::getStatus, CABINET_STATUS_IN_BAG)
                    .set(CabinetItem::getStatus, CABINET_STATUS_APPLIED));
        }
    }

    private void assertItemsNotInPendingApply(Long userId, List<Long> itemIds) {
        List<DeliveryApply> pendingApplies = iDeliveryApplyService.list(new LambdaQueryWrapper<DeliveryApply>()
                .eq(DeliveryApply::getUserId, userId)
                .eq(DeliveryApply::getStatus, APPLY_STATUS_PENDING));
        if (CollectionUtils.isEmpty(pendingApplies)) {
            return;
        }
        for (DeliveryApply existing : pendingApplies) {
            List<Long> existingIds = parseItemIds(existing.getItemIds());
            for (Long itemId : itemIds) {
                if (existingIds.contains(itemId)) {
                    throw new BizException(AppError.DELIVERY_APPLY_ITEM_DUPLICATE);
                }
            }
        }
    }

    private void markItemsApplied(List<Long> itemIds) {
        boolean updated = iCabinetItemService.update(new LambdaUpdateWrapper<CabinetItem>()
                .in(CabinetItem::getId, itemIds)
                .eq(CabinetItem::getStatus, CABINET_STATUS_IN_BAG)
                .set(CabinetItem::getStatus, CABINET_STATUS_APPLIED));
        if (!updated) {
            throw new BizException(AppError.CABINET_ITEM_STATUS_ERROR);
        }
    }

    private boolean needPayFreight(DeliveryApply apply) {
        if (apply.getFreightAmount() == null || apply.getFreightAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        if (!Objects.equals(apply.getStatus(), APPLY_STATUS_PENDING)) {
            return false;
        }
        return !Objects.equals(apply.getFreightPaid(), 1);
    }

    private boolean isReadyToShip(DeliveryApply apply) {
        if (!Objects.equals(apply.getStatus(), APPLY_STATUS_PENDING)) {
            return false;
        }
        if (apply.getFreightAmount() != null && apply.getFreightAmount().compareTo(BigDecimal.ZERO) > 0
                && !Objects.equals(apply.getFreightPaid(), 1)) {
            return false;
        }
        List<Long> itemIds = parseItemIds(apply.getItemIds());
        if (CollectionUtils.isEmpty(itemIds)) {
            return false;
        }
        long appliedCount = iCabinetItemService.count(new LambdaQueryWrapper<CabinetItem>()
                .in(CabinetItem::getId, itemIds)
                .eq(CabinetItem::getStatus, CABINET_STATUS_APPLIED));
        return appliedCount == itemIds.size();
    }

    private DeliveryApply requireApply(Long id) {
        DeliveryApply apply = iDeliveryApplyService.getById(id);
        if (apply == null) {
            throw new BizException(AppError.DELIVERY_APPLY_NOT_FOUND);
        }
        return apply;
    }

    private List<Long> parseItemIds(String itemIdsJson) {
        if (StringUtils.isBlank(itemIdsJson)) {
            return Collections.emptyList();
        }
        String trimmed = itemIdsJson.trim();
        try {
            if (trimmed.startsWith("[")) {
                List<Long> itemIds = JSON.parseArray(trimmed, Long.class);
                return itemIds == null ? Collections.emptyList() : itemIds.stream().filter(Objects::nonNull).collect(Collectors.toList());
            }
            if (trimmed.matches("^\\d+$")) {
                return Collections.singletonList(Long.valueOf(trimmed));
            }
            return java.util.Arrays.stream(trimmed.split(","))
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .map(Long::valueOf)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private Map<Long, UserEntity> loadUserMap(List<DeliveryApply> applies) {
        if (CollectionUtils.isEmpty(applies)) {
            return new HashMap<>();
        }
        Set<Long> userIds = applies.stream().map(DeliveryApply::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());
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

    private DeliveryApplyVo toAdminVo(DeliveryApply apply, UserEntity user, boolean withItems) {
        DeliveryApplyVo vo = toVo(apply, needPayFreight(apply));
        if (user != null) {
            vo.setUserName(user.getUserName());
            vo.setUserPhone(user.getPhone());
        }
        vo.setReadyToShip(isReadyToShip(apply));
        if (withItems) {
            vo.setItems(loadApplyItems(apply.getItemIds()));
        }
        return vo;
    }

    private List<DeliveryApplyItemVo> loadApplyItems(String itemIdsJson) {
        List<Long> itemIds = parseItemIds(itemIdsJson);
        if (CollectionUtils.isEmpty(itemIds)) {
            return Collections.emptyList();
        }
        List<CabinetItem> items = iCabinetItemService.listByIds(itemIds);
        if (CollectionUtils.isEmpty(items)) {
            return Collections.emptyList();
        }
        Map<Long, CabinetItem> itemMap = items.stream().collect(Collectors.toMap(CabinetItem::getId, item -> item, (a, b) -> a));
        List<DeliveryApplyItemVo> voList = new ArrayList<>();
        for (Long itemId : itemIds) {
            CabinetItem item = itemMap.get(itemId);
            DeliveryApplyItemVo itemVo = new DeliveryApplyItemVo();
            itemVo.setId(itemId);
            if (item == null) {
                itemVo.setName("赏品#" + itemId);
                itemVo.setGoodsType(1);
                itemVo.setStatus(CABINET_STATUS_APPLIED);
                voList.add(itemVo);
                continue;
            }
            itemVo.setName(StringUtils.defaultIfBlank(item.getName(), "赏品#" + itemId));
            itemVo.setImageUrl(item.getImageUrl());
            itemVo.setGoodsType(item.getGoodsType());
            itemVo.setSource(item.getSource());
            itemVo.setStatus(item.getStatus());
            voList.add(itemVo);
        }
        return voList;
    }

    private DeliveryApply getOwnedApply(Long userId, Long id) {
        DeliveryApply apply = iDeliveryApplyService.getById(id);
        if (apply == null || !Objects.equals(apply.getUserId(), userId)) {
            throw new BizException(AppError.DELIVERY_APPLY_NOT_FOUND);
        }
        return apply;
    }

    private DeliveryApplyVo toVo(DeliveryApply apply, boolean needPayFreight) {
        DeliveryApplyVo vo = new DeliveryApplyVo();
        BeanUtils.copyProperties(apply, vo);
        vo.setNeedPayFreight(needPayFreight);
        vo.setAddressText(formatAddressSnapshot(apply.getAddressSnapshot()));
        vo.setStatusText(formatApplyStatus(apply.getStatus(), needPayFreight));
        vo.setCanViewLogistics(canViewLogistics(apply));
        vo.setCanCancel(canCancel(apply));
        if (needPayFreight && apply.getFreightAmount() != null && apply.getFreightAmount().compareTo(BigDecimal.ZERO) > 0) {
            PlusCoinFreightDeductResult preview = plusCoinFreightDeductSupport.preview(apply.getUserId(), apply.getFreightAmount());
            vo.setMaxPlusCoinUsable(preview.getMaxPlusCoinUsable());
            vo.setMaxPlusCoinDeduct(preview.getMaxPlusCoinDeduct());
        }
        fillItemSummary(vo, apply.getItemIds());
        return vo;
    }

    private void fillItemSummary(DeliveryApplyVo vo, String itemIdsJson) {
        List<DeliveryApplyItemVo> items = loadApplyItems(itemIdsJson);
        if (CollectionUtils.isEmpty(items)) {
            return;
        }
        vo.setCoverImageUrl(items.get(0).getImageUrl());
        vo.setItemNamesText(items.stream()
                .map(DeliveryApplyItemVo::getName)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining("、")));
    }

    private void validateFreightPayable(DeliveryApply apply) {
        if (apply.getFreightAmount() == null || apply.getFreightAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException(AppError.DELIVERY_FREIGHT_NOT_REQUIRED);
        }
        if (!needPayFreight(apply)) {
            throw new BizException(AppError.DELIVERY_FREIGHT_ALREADY_PAID);
        }
    }

    private boolean hasFreightDeductApplied(DeliveryApply apply) {
        return apply.getCashPayAmount() != null;
    }

    private BigDecimal calcCashBaseAfterCoupon(BigDecimal freightAmount, BigDecimal couponAmount) {
        return MallOrderAmountCalculator.calcPayAmount(BigDecimal.ZERO, freightAmount, couponAmount);
    }

    private FreightPayContext buildFreightPayContext(Long userId, DeliveryApply apply, DeliveryPayFreightBo bo) {
        UserCoupon coupon = couponService.validateForOrder(userId, bo.getCouponId(), apply.getFreightAmount());
        BigDecimal couponAmount = coupon == null ? BigDecimal.ZERO : coupon.getAmount();
        Long couponId = coupon == null ? null : coupon.getId();
        BigDecimal cashBase = calcCashBaseAfterCoupon(apply.getFreightAmount(), couponAmount);
        boolean usePlusCoin = Boolean.TRUE.equals(bo.getUsePlusCoin());
        FreightPayContext ctx = new FreightPayContext();
        ctx.couponId = couponId;
        ctx.couponAmount = couponAmount;
        ctx.usePlusCoin = usePlusCoin;
        ctx.preview = plusCoinFreightDeductSupport.calculate(userId, cashBase, false);
        ctx.deduct = plusCoinFreightDeductSupport.calculate(userId, cashBase, usePlusCoin);
        return ctx;
    }

    private void redeemFreightCouponIfNeeded(DeliveryApply apply) {
        if (apply == null || apply.getCouponId() == null) {
            return;
        }
        if (apply.getCouponAmount() == null || apply.getCouponAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        couponService.redeem(apply.getCouponId(), apply.getId());
    }

    private static final class FreightPayContext {
        private Long couponId;
        private BigDecimal couponAmount = BigDecimal.ZERO;
        private boolean usePlusCoin;
        private PlusCoinFreightDeductResult preview;
        private PlusCoinFreightDeductResult deduct;
    }

    private PlusCoinFreightDeductResult toDeductResult(DeliveryApply apply) {
        PlusCoinFreightDeductResult result = new PlusCoinFreightDeductResult();
        result.setPlusCoinUsed(apply.getPlusCoinUsed() == null ? 0 : apply.getPlusCoinUsed().intValue());
        result.setPlusCoinDeduct(apply.getPlusCoinDeduct() == null ? BigDecimal.ZERO : apply.getPlusCoinDeduct());
        result.setCashPayAmount(apply.getCashPayAmount() == null ? apply.getFreightAmount() : apply.getCashPayAmount());
        return result;
    }

    private DeliveryPayFreightVo buildPayFreightVo(DeliveryApply apply,
                                                   PlusCoinFreightDeductResult preview,
                                                   PlusCoinFreightDeductResult deduct) {
        DeliveryPayFreightVo vo = new DeliveryPayFreightVo();
        vo.setApplyNo(apply.getApplyNo());
        vo.setFreightAmount(apply.getFreightAmount());
        vo.setBusinessType(BusinessType.DELIVERY_FREIGHT.getCode());
        vo.setMaxPlusCoinUsable(preview.getMaxPlusCoinUsable());
        vo.setMaxPlusCoinDeduct(preview.getMaxPlusCoinDeduct());
        vo.setPlusCoinUsed(deduct.getPlusCoinUsed());
        vo.setPlusCoinDeduct(deduct.getPlusCoinDeduct());
        vo.setCashPayAmount(deduct.getCashPayAmount());
        if (vo.getCouponAmount() == null) {
            vo.setCouponAmount(apply.getCouponAmount() == null ? BigDecimal.ZERO : apply.getCouponAmount());
        }
        return vo;
    }

    private boolean canCancel(DeliveryApply apply) {
        return apply != null && Objects.equals(apply.getStatus(), APPLY_STATUS_PENDING);
    }

    private boolean canViewLogistics(DeliveryApply apply) {
        if (apply == null || apply.getStatus() == null || apply.getStatus() < APPLY_STATUS_SHIPPED) {
            return false;
        }
        return StringUtils.isNotBlank(apply.getExpressCompany()) && StringUtils.isNotBlank(apply.getExpressNo());
    }

    private String formatAddressSnapshot(String addressSnapshot) {
        if (StringUtils.isBlank(addressSnapshot)) {
            return "-";
        }
        try {
            UserAddress address = JSON.parseObject(addressSnapshot, UserAddress.class);
            if (address == null) {
                return addressSnapshot;
            }
            StringBuilder builder = new StringBuilder();
            if (StringUtils.isNotBlank(address.getName())) {
                builder.append(address.getName()).append(' ');
            }
            if (StringUtils.isNotBlank(address.getPhone())) {
                builder.append(address.getPhone()).append(' ');
            }
            if (StringUtils.isNotBlank(address.getProvince())) {
                builder.append(address.getProvince());
            }
            if (StringUtils.isNotBlank(address.getCity())) {
                builder.append(address.getCity());
            }
            if (StringUtils.isNotBlank(address.getDistrict())) {
                builder.append(address.getDistrict());
            }
            if (StringUtils.isNotBlank(address.getDetail())) {
                builder.append(address.getDetail());
            }
            String text = builder.toString().trim();
            return StringUtils.isNotBlank(text) ? text : addressSnapshot;
        } catch (Exception e) {
            return addressSnapshot;
        }
    }

    private String formatApplyStatus(Integer status, boolean needPayFreight) {
        if (needPayFreight) {
            return "待支付运费";
        }
        if (status == null) {
            return "-";
        }
        if (status == APPLY_STATUS_PENDING) {
            return "待发货";
        }
        if (status == APPLY_STATUS_SHIPPED) {
            return "已发货";
        }
        if (status == APPLY_STATUS_COMPLETED) {
            return "已完成";
        }
        if (status == APPLY_STATUS_CANCELLED) {
            return "已取消";
        }
        return String.valueOf(status);
    }

    private BigDecimal readConfigDecimal(String key, BigDecimal defaultValue) {
        String val = ConfigUtil.getConfigValueOrDefault(key);
        if (val == null) {
            return defaultValue;
        }
        try {
            return new BigDecimal(val);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private int readConfigInt(String key, int defaultValue) {
        String val = ConfigUtil.getConfigValueOrDefault(key);
        if (val == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
