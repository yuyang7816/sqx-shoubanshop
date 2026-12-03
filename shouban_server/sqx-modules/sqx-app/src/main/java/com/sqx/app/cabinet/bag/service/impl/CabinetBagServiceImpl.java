package com.sqx.app.cabinet.bag.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.cabinet.bag.db.service.ICabinetItemService;
import com.sqx.app.cabinet.bag.domain.bo.CabinetBagAdminInfoBo;
import com.sqx.app.cabinet.bag.domain.bo.CabinetBagAdminPageBo;
import com.sqx.app.cabinet.bag.domain.bo.CabinetListBo;
import com.sqx.app.cabinet.bag.domain.entity.CabinetItem;
import com.sqx.app.cabinet.bag.domain.vo.CabinetBagAdminDetailVo;
import com.sqx.app.cabinet.bag.domain.vo.CabinetBagAdminVo;
import com.sqx.app.cabinet.bag.domain.vo.CabinetCountVo;
import com.sqx.app.cabinet.bag.domain.vo.CabinetDeliveryBriefVo;
import com.sqx.app.cabinet.bag.domain.vo.CabinetItemVo;
import com.sqx.app.cabinet.bag.domain.vo.CabinetSourceOrderVo;
import com.sqx.app.cabinet.bag.enums.CabinetGoodsType;
import com.sqx.app.cabinet.bag.enums.CabinetItemSource;
import com.sqx.app.cabinet.bag.service.CabinetBagService;
import com.sqx.app.cabinet.delivery.db.service.IDeliveryApplyService;
import com.sqx.app.cabinet.delivery.domain.entity.DeliveryApply;
import com.sqx.app.cabinet.demon.db.service.IDemonCabinetItemService;
import com.sqx.app.cabinet.demon.domain.entity.DemonCabinetItem;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.prize.draw.db.service.IDrawOrderService;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;
import com.sqx.app.prize.draw.enums.DrawType;
import com.sqx.common.core.exception.BizException;
import com.alibaba.fastjson2.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CabinetBagServiceImpl implements CabinetBagService {

    private static final int STATUS_IN_BAG = 0;
    private static final int STATUS_APPLIED = 1;
    private static final int STATUS_IN_DEMON = 2;
    private static final int STATUS_SHIPPED = 3;
    private static final int DELIVERY_STATUS_SHIPPED = 1;
    private static final int DELIVERY_STATUS_COMPLETED = 2;
    private static final int DEMON_STATUS_AVAILABLE = 0;

    @Resource
    private ICabinetItemService iCabinetItemService;
    @Resource
    private IDemonCabinetItemService iDemonCabinetItemService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IDrawOrderService iDrawOrderService;
    @Resource
    private IDeliveryApplyService iDeliveryApplyService;

    @Override
    public List<CabinetItemVo> list(Long userId, CabinetListBo bo) {
        LambdaQueryWrapper<CabinetItem> wrapper = new LambdaQueryWrapper<CabinetItem>()
                .eq(CabinetItem::getUserId, userId)
                .eq(CabinetItem::getStatus, STATUS_IN_BAG)
                .orderByDesc(CabinetItem::getCreateTime);
        if (bo != null && bo.getGoodsType() != null) {
            wrapper.eq(CabinetItem::getGoodsType, bo.getGoodsType());
        }
        return iCabinetItemService.list(wrapper).stream()
                .map(this::toVo)
                .collect(Collectors.toList());
    }

    @Override
    public CabinetCountVo count(Long userId) {
        LambdaQueryWrapper<CabinetItem> base = new LambdaQueryWrapper<CabinetItem>()
                .eq(CabinetItem::getUserId, userId)
                .eq(CabinetItem::getStatus, STATUS_IN_BAG);
        long total = iCabinetItemService.count(base);
        long spotCount = iCabinetItemService.count(new LambdaQueryWrapper<CabinetItem>()
                .eq(CabinetItem::getUserId, userId)
                .eq(CabinetItem::getStatus, STATUS_IN_BAG)
                .eq(CabinetItem::getGoodsType, CabinetGoodsType.SPOT.getCode()));
        long presaleCount = iCabinetItemService.count(new LambdaQueryWrapper<CabinetItem>()
                .eq(CabinetItem::getUserId, userId)
                .eq(CabinetItem::getStatus, STATUS_IN_BAG)
                .eq(CabinetItem::getGoodsType, CabinetGoodsType.PRESALE.getCode()));
        CabinetCountVo vo = new CabinetCountVo();
        vo.setCount(total);
        vo.setSpotCount(spotCount);
        vo.setPresaleCount(presaleCount);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int moveToDemon(Long userId, List<Long> itemIds) {
        List<Long> distinctIds = itemIds.stream().distinct().collect(Collectors.toList());
        List<CabinetItem> items = iCabinetItemService.listByIds(distinctIds);
        if (items.size() != distinctIds.size()) {
            throw new BizException(AppError.CABINET_ITEM_NOT_FOUND);
        }
        int moved = 0;
        for (CabinetItem item : items) {
            if (!Objects.equals(item.getUserId(), userId)) {
                throw new BizException(AppError.CABINET_ITEM_NOT_FOUND);
            }
            if (!Objects.equals(item.getStatus(), STATUS_IN_BAG)) {
                throw new BizException(AppError.CABINET_ITEM_STATUS_ERROR);
            }
            item.setStatus(STATUS_IN_DEMON);
            iCabinetItemService.updateById(item);

            DemonCabinetItem demonItem = new DemonCabinetItem();
            demonItem.setUserId(userId);
            demonItem.setName(item.getName());
            demonItem.setImageUrl(item.getImageUrl());
            demonItem.setGoodsType(item.getGoodsType());
            demonItem.setStatus(DEMON_STATUS_AVAILABLE);
            iDemonCabinetItemService.save(demonItem);
            moved++;
        }
        return moved;
    }

    @Override
    public IPage<CabinetBagAdminVo> adminPage(CabinetBagAdminPageBo bo) {
        // 按手机号精确匹配用户
        List<Long> userIds = null;
        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            List<UserEntity> users = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                    .eq(UserEntity::getPhone, bo.getUserPhone()));
            if (CollectionUtils.isEmpty(users)) {
                return new Page<>(bo.getPage(), bo.getLimit(), 0);
            }
            userIds = users.stream().map(UserEntity::getUserId).collect(Collectors.toList());
        }

        LambdaQueryWrapper<CabinetItem> wrapper = new LambdaQueryWrapper<CabinetItem>()
                .like(StringUtils.isNotBlank(bo.getName()), CabinetItem::getName, bo.getName())
                .eq(bo.getGoodsType() != null, CabinetItem::getGoodsType, bo.getGoodsType())
                .eq(bo.getSource() != null, CabinetItem::getSource, bo.getSource())
                .eq(bo.getStatus() != null, CabinetItem::getStatus, bo.getStatus())
                .orderByDesc(CabinetItem::getCreateTime);
        if (CollectionUtils.isNotEmpty(userIds)) {
            wrapper.in(CabinetItem::getUserId, userIds);
        }

        Page<CabinetItem> page = new Page<>(bo.getPage(), bo.getLimit());
        iCabinetItemService.page(page, wrapper);

        Set<Long> ids = page.getRecords().stream().map(CabinetItem::getUserId).collect(Collectors.toSet());
        Map<Long, UserEntity> userMap = CollectionUtils.isEmpty(ids) ? Collections.emptyMap()
                : iUserService.listByIds(ids).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));

        List<CabinetBagAdminVo> vos = page.getRecords().stream().map(item -> {
            CabinetBagAdminVo vo = new CabinetBagAdminVo();
            BeanUtils.copyProperties(item, vo);
            CabinetItemSource source = CabinetItemSource.fromCode(item.getSource());
            if (source != null) {
                vo.setSourceName(source.getDesc());
            }
            UserEntity u = userMap.get(item.getUserId());
            if (u != null) {
                vo.setUserName(u.getUserName());
                vo.setUserPhone(u.getPhone());
            }
            return vo;
        }).collect(Collectors.toList());

        IPage<CabinetBagAdminVo> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(vos);
        return result;
    }

    @Override
    public CabinetBagAdminDetailVo adminInfo(CabinetBagAdminInfoBo bo) {
        CabinetItem item = iCabinetItemService.getById(bo.getId());
        if (item == null) {
            throw new BizException(AppError.CABINET_ITEM_NOT_FOUND);
        }
        CabinetBagAdminDetailVo vo = new CabinetBagAdminDetailVo();
        BeanUtils.copyProperties(item, vo);
        CabinetItemSource source = CabinetItemSource.fromCode(item.getSource());
        if (source != null) {
            vo.setSourceName(source.getDesc());
        }
        UserEntity user = iUserService.getById(item.getUserId());
        if (user != null) {
            vo.setUserId(user.getUserId());
            vo.setUserName(user.getUserName());
            vo.setUserPhone(user.getPhone());
        }
        vo.setSourceOrder(loadSourceOrder(item));
        vo.setDeliveryApply(loadDeliveryApply(item));
        return vo;
    }

    private CabinetDeliveryBriefVo loadDeliveryApply(CabinetItem item) {
        if (item == null || item.getId() == null || item.getUserId() == null) {
            return null;
        }
        if (!Objects.equals(item.getStatus(), STATUS_APPLIED) && !Objects.equals(item.getStatus(), STATUS_SHIPPED)) {
            return null;
        }
        List<DeliveryApply> applies = iDeliveryApplyService.list(new LambdaQueryWrapper<DeliveryApply>()
                .eq(DeliveryApply::getUserId, item.getUserId())
                .orderByDesc(DeliveryApply::getCreateTime));
        if (CollectionUtils.isEmpty(applies)) {
            return null;
        }
        for (DeliveryApply apply : applies) {
            List<Long> itemIds = parseItemIds(apply.getItemIds());
            if (!itemIds.contains(item.getId())) {
                continue;
            }
            CabinetDeliveryBriefVo vo = new CabinetDeliveryBriefVo();
            vo.setId(apply.getId());
            vo.setApplyNo(apply.getApplyNo());
            vo.setStatus(apply.getStatus());
            vo.setStatusText(formatDeliveryApplyStatus(apply.getStatus()));
            vo.setExpressCompany(apply.getExpressCompany());
            vo.setExpressNo(apply.getExpressNo());
            vo.setShipTime(apply.getShipTime());
            vo.setCanViewLogistics(canViewDeliveryLogistics(apply));
            return vo;
        }
        return null;
    }

    private boolean canViewDeliveryLogistics(DeliveryApply apply) {
        if (apply == null || apply.getStatus() == null || apply.getStatus() < DELIVERY_STATUS_SHIPPED) {
            return false;
        }
        return StringUtils.isNotBlank(apply.getExpressCompany()) && StringUtils.isNotBlank(apply.getExpressNo());
    }

    private String formatDeliveryApplyStatus(Integer status) {
        if (status == null) {
            return "-";
        }
        if (status == 0) {
            return "待处理";
        }
        if (status == DELIVERY_STATUS_SHIPPED) {
            return "已发货";
        }
        if (status == DELIVERY_STATUS_COMPLETED) {
            return "已完成";
        }
        return String.valueOf(status);
    }

    private List<Long> parseItemIds(String itemIdsJson) {
        if (StringUtils.isBlank(itemIdsJson)) {
            return Collections.emptyList();
        }
        List<Long> itemIds = JSON.parseArray(itemIdsJson, Long.class);
        return itemIds == null ? Collections.emptyList() : itemIds;
    }

    private CabinetSourceOrderVo loadSourceOrder(CabinetItem item) {
        CabinetItemSource source = CabinetItemSource.fromCode(item.getSource());
        if (source == null) {
            return null;
        }
        if (source == CabinetItemSource.HOUSE || item.getSourceOrderId() == null) {
            CabinetSourceOrderVo vo = new CabinetSourceOrderVo();
            vo.setOrderType(source.getDesc());
            vo.setTitle(item.getName());
            vo.setStatusText("活动发放");
            return vo;
        }
        if (source == CabinetItemSource.MALL) {
            MallOrder order = iMallOrderService.getById(item.getSourceOrderId());
            if (order == null) {
                return null;
            }
            CabinetSourceOrderVo vo = new CabinetSourceOrderVo();
            vo.setOrderId(order.getId());
            vo.setOrderNo(order.getOrderNo());
            vo.setOrderType("商城订单");
            vo.setTitle(order.getGoodsName());
            vo.setQuantity(order.getQuantity());
            vo.setPayAmount(order.getPayAmount());
            vo.setStatus(order.getStatus());
            vo.setStatusText(formatMallOrderStatus(order.getStatus()));
            vo.setPayType(order.getPayType());
            vo.setDeliveryType(order.getDeliveryType());
            vo.setDeliveryTypeText(formatMallDeliveryType(order.getDeliveryType()));
            vo.setPayTime(order.getPayTime());
            vo.setCreateTime(order.getCreateTime());
            return vo;
        }
        DrawOrder order = iDrawOrderService.getById(item.getSourceOrderId());
        if (order == null) {
            return null;
        }
        CabinetSourceOrderVo vo = new CabinetSourceOrderVo();
        vo.setOrderId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setOrderType(Objects.equals(order.getDrawType(), DrawType.PLUS.getCode()) ? "PLUS赏订单" : "一番赏订单");
        vo.setTitle(item.getName());
        vo.setQuantity(order.getDrawCount());
        vo.setPayAmount(order.getPayAmount());
        vo.setStatus(order.getStatus());
        vo.setStatusText(formatDrawOrderStatus(order.getStatus()));
        vo.setPayType(order.getPayType());
        vo.setPayTime(order.getPayTime());
        vo.setCreateTime(order.getCreateTime());
        return vo;
    }

    private String formatMallOrderStatus(Integer status) {
        if (status == null) {
            return "-";
        }
        switch (status) {
            case 0: return "待支付";
            case 1: return "待发货";
            case 2: return "已发货";
            case 3: return "已完成";
            case 4: return "已取消";
            default: return String.valueOf(status);
        }
    }

    private String formatMallDeliveryType(Integer deliveryType) {
        if (deliveryType == null) {
            return "-";
        }
        if (deliveryType == 1) {
            return "快递配送";
        }
        if (deliveryType == 2) {
            return "放入赏袋";
        }
        return String.valueOf(deliveryType);
    }

    private String formatDrawOrderStatus(Integer status) {
        if (status == null) {
            return "-";
        }
        switch (status) {
            case 0: return "待支付";
            case 1: return "已支付";
            case 2: return "已开奖";
            case 3: return "已取消";
            default: return String.valueOf(status);
        }
    }

    private CabinetItemVo toVo(CabinetItem item) {
        CabinetItemVo vo = new CabinetItemVo();
        BeanUtils.copyProperties(item, vo);
        CabinetItemSource source = CabinetItemSource.fromCode(item.getSource());
        if (source != null) {
            vo.setSourceName(source.getDesc());
        }
        return vo;
    }
}
