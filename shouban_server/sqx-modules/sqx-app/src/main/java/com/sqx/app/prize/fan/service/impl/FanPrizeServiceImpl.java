package com.sqx.app.prize.fan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.prize.draw.db.service.IDrawOrderService;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;
import com.sqx.app.prize.draw.engine.FanDrawEngine;
import com.sqx.app.prize.draw.enums.DrawOrderStatus;
import com.sqx.app.prize.draw.enums.DrawType;
import com.sqx.app.prize.fan.db.service.IPrizeFanBoxService;
import com.sqx.app.prize.fan.db.service.IPrizeFanDrawTierService;
import com.sqx.app.prize.fan.db.service.IPrizeFanItemService;
import com.sqx.app.prize.fan.db.service.IPrizeFanPackService;
import com.sqx.app.prize.fan.domain.bo.*;
import com.sqx.app.prize.fan.domain.entity.PrizeFanBox;
import com.sqx.app.prize.fan.domain.entity.PrizeFanDrawTier;
import com.sqx.app.prize.fan.domain.entity.PrizeFanItem;
import com.sqx.app.prize.fan.domain.entity.PrizeFanPack;
import com.sqx.app.prize.fan.domain.vo.PrizeFanBoxVo;
import com.sqx.app.prize.fan.domain.vo.PrizeFanDrawTierVo;
import com.sqx.app.prize.fan.domain.vo.PrizeFanItemVo;
import com.sqx.app.prize.fan.domain.vo.PrizeFanPackVo;
import com.sqx.app.prize.fan.service.FanPrizeService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class FanPrizeServiceImpl implements FanPrizeService {

    private static final int ON_SHELF = 1;
    private static final int BOX_ACTIVE = 0;
    private static final int BOX_ENABLED = 1;
    private static final int DEFAULT_ALL_UNLOCK_DRAWS = 10;

    @Resource
    private IPrizeFanPackService iPrizeFanPackService;
    @Resource
    private IPrizeFanBoxService iPrizeFanBoxService;
    @Resource
    private IPrizeFanItemService iPrizeFanItemService;
    @Resource
    private IPrizeFanDrawTierService iPrizeFanDrawTierService;
    @Resource
    private IDrawOrderService iDrawOrderService;

    @Override
    public IPage<PrizeFanPackVo> page(PrizeFanPageBo bo) {
        Page<PrizeFanPack> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PrizeFanPack> wrapper = new LambdaQueryWrapper<PrizeFanPack>()
                .eq(PrizeFanPack::getStatus, ON_SHELF)
                .orderByDesc(PrizeFanPack::getCreateTime);
        IPage<PrizeFanPack> iPage = iPrizeFanPackService.page(page, wrapper);
        return toPackVoPage(iPage, false);
    }

    @Override
    public PrizeFanPackVo info(PrizeFanInfoBo bo) {
        PrizeFanPack pack = getOnShelfPack(bo.getId());
        PrizeFanPackVo vo = toPackVo(pack, false);
        vo.setDrawTiers(listDrawTierVos(pack.getId(), false));
        normalizeAllUnlockDraws(vo);
        return vo;
    }

    @Override
    public PrizeFanBoxVo boxInfo(PrizeFanBoxInfoBo bo, Long userId) {
        PrizeFanBox box = requireEnabledBox(bo.getBoxId());
        return toBoxVo(box, true, userId);
    }

    @Override
    public List<PrizeFanBoxVo> boxList(PrizeFanBoxListBo bo) {
        getOnShelfPack(bo.getPackId());
        return listBoxVos(bo, false, true);
    }

    @Override
    public PrizeFanPack getOnShelfPack(Long packId) {
        PrizeFanPack pack = iPrizeFanPackService.getById(packId);
        if (pack == null || !Objects.equals(pack.getStatus(), ON_SHELF)) {
            throw new BizException(AppError.PACK_NOT_FOUND);
        }
        return pack;
    }

    @Override
    public PrizeFanBox getAvailableBox(Long boxId) {
        PrizeFanBox box = requireEnabledBox(boxId);
        if (!Objects.equals(box.getStatus(), BOX_ACTIVE)) {
            throw new BizException(AppError.BOX_SOLD_OUT);
        }
        List<PrizeFanItem> items = listAvailableItems(boxId);
        if (FanDrawEngine.remainTotal(items) <= 0) {
            throw new BizException(AppError.BOX_SOLD_OUT);
        }
        return box;
    }

    @Override
    public List<PrizeFanItem> listAvailableItems(Long boxId) {
        return iPrizeFanItemService.list(new LambdaQueryWrapper<PrizeFanItem>()
                .eq(PrizeFanItem::getBoxId, boxId)
                .gt(PrizeFanItem::getRemainQty, 0));
    }

    @Override
    public int countUserDrawCount(Long userId, Long boxId) {
        if (userId == null || boxId == null) {
            return 0;
        }
        List<DrawOrder> orders = iDrawOrderService.list(new LambdaQueryWrapper<DrawOrder>()
                .eq(DrawOrder::getUserId, userId)
                .eq(DrawOrder::getBoxId, boxId)
                .eq(DrawOrder::getDrawType, DrawType.FAN.getCode())
                .in(DrawOrder::getStatus, Arrays.asList(
                        DrawOrderStatus.PAID.getCode(),
                        DrawOrderStatus.DRAWN.getCode())));
        if (CollectionUtils.isEmpty(orders)) {
            return 0;
        }
        return orders.stream()
                .mapToInt(order -> order.getDrawCount() == null ? 0 : order.getDrawCount())
                .sum();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePack(PrizeFanPackSaveBo bo) {
        PrizeFanPack pack = new PrizeFanPack();
        BeanUtils.copyProperties(bo, pack);
        pack.setStatus(ON_SHELF);
        if (pack.getBoxCount() == null || pack.getBoxCount() < 1) {
            pack.setBoxCount(1);
        }
        if (pack.getAllUnlockDraws() == null || pack.getAllUnlockDraws() < 1) {
            pack.setAllUnlockDraws(DEFAULT_ALL_UNLOCK_DRAWS);
        }
        iPrizeFanPackService.save(pack);
        createBoxesForPack(pack.getId(), pack.getBoxCount());
        seedDefaultDrawTiers(pack);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePack(PrizeFanPackUpdateBo bo) {
        PrizeFanPack existing = requirePack(bo.getId());
        PrizeFanPack pack = new PrizeFanPack();
        BeanUtils.copyProperties(bo, pack);
        if (pack.getAllUnlockDraws() == null) {
            pack.setAllUnlockDraws(existing.getAllUnlockDraws());
        }
        iPrizeFanPackService.updateById(pack);
        if (bo.getBoxCount() != null && bo.getBoxCount() > existing.getBoxCount()) {
            int currentMax = getMaxBoxNo(bo.getId());
            for (int boxNo = currentMax + 1; boxNo <= bo.getBoxCount(); boxNo++) {
                createBox(bo.getId(), boxNo, null);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePack(PrizeFanInfoBo bo) {
        requirePack(bo.getId());
        List<PrizeFanBox> boxes = iPrizeFanBoxService.list(new LambdaQueryWrapper<PrizeFanBox>()
                .eq(PrizeFanBox::getPackId, bo.getId()));
        if (CollectionUtils.isNotEmpty(boxes)) {
            List<Long> boxIds = boxes.stream().map(PrizeFanBox::getId).collect(Collectors.toList());
            iPrizeFanItemService.remove(new LambdaQueryWrapper<PrizeFanItem>()
                    .in(PrizeFanItem::getBoxId, boxIds));
            iPrizeFanBoxService.remove(new LambdaQueryWrapper<PrizeFanBox>()
                    .eq(PrizeFanBox::getPackId, bo.getId()));
        }
        iPrizeFanDrawTierService.remove(new LambdaQueryWrapper<PrizeFanDrawTier>()
                .eq(PrizeFanDrawTier::getPackId, bo.getId()));
        iPrizeFanPackService.removeById(bo.getId());
    }

    @Override
    public void updatePackShelf(PrizeFanPackShelfBo bo) {
        requirePack(bo.getId());
        PrizeFanPack pack = new PrizeFanPack();
        pack.setId(bo.getId());
        pack.setStatus(bo.getStatus());
        iPrizeFanPackService.updateById(pack);
    }

    @Override
    public IPage<PrizeFanPackVo> adminPage(PrizeFanPageBo bo) {
        Page<PrizeFanPack> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PrizeFanPack> wrapper = new LambdaQueryWrapper<PrizeFanPack>()
                .like(StringUtils.isNotBlank(bo.getName()), PrizeFanPack::getName, bo.getName())
                .eq(bo.getStatus() != null, PrizeFanPack::getStatus, bo.getStatus())
                .orderByDesc(PrizeFanPack::getCreateTime);
        return toPackVoPage(iPrizeFanPackService.page(page, wrapper), false);
    }

    @Override
    public PrizeFanPackVo adminInfo(PrizeFanInfoBo bo) {
        PrizeFanPack pack = requirePack(bo.getId());
        PrizeFanPackVo vo = toPackVo(pack, false);
        PrizeFanBoxListBo boxListBo = new PrizeFanBoxListBo();
        boxListBo.setPackId(pack.getId());
        vo.setBoxes(listBoxVos(boxListBo, false, false));
        vo.setDrawTiers(listDrawTierVos(pack.getId(), true));
        normalizeAllUnlockDraws(vo);
        return vo;
    }

    @Override
    public List<PrizeFanBoxVo> adminBoxList(PrizeFanBoxListBo bo) {
        requirePack(bo.getPackId());
        return listBoxVos(bo, false, false);
    }

    @Override
    public PrizeFanBoxVo adminBoxInfo(PrizeFanBoxInfoBo bo) {
        PrizeFanBox box = requireBox(bo.getBoxId());
        return toBoxVo(box, true, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBox(PrizeFanBoxSaveBo bo) {
        requirePack(bo.getPackId());
        int nextBoxNo = getMaxBoxNo(bo.getPackId()) + 1;
        createBox(bo.getPackId(), nextBoxNo, bo.getCoverImageUrl());
        PrizeFanPack update = new PrizeFanPack();
        update.setId(bo.getPackId());
        update.setBoxCount(nextBoxNo);
        iPrizeFanPackService.updateById(update);
    }

    @Override
    public void updateBox(PrizeFanBoxUpdateBo bo) {
        requireBox(bo.getBoxId());
        PrizeFanBox box = new PrizeFanBox();
        box.setId(bo.getBoxId());
        box.setCoverImageUrl(bo.getCoverImageUrl());
        iPrizeFanBoxService.updateById(box);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBox(PrizeFanBoxDeleteBo bo) {
        PrizeFanBox box = requireBox(bo.getBoxId());
        iPrizeFanItemService.remove(new LambdaQueryWrapper<PrizeFanItem>()
                .eq(PrizeFanItem::getBoxId, bo.getBoxId()));
        iPrizeFanBoxService.removeById(bo.getBoxId());
        long remainCount = iPrizeFanBoxService.count(new LambdaQueryWrapper<PrizeFanBox>()
                .eq(PrizeFanBox::getPackId, box.getPackId()));
        PrizeFanPack update = new PrizeFanPack();
        update.setId(box.getPackId());
        update.setBoxCount((int) remainCount);
        iPrizeFanPackService.updateById(update);
    }

    @Override
    public void updateBoxEnabled(PrizeFanBoxEnabledBo bo) {
        requireBox(bo.getBoxId());
        PrizeFanBox box = new PrizeFanBox();
        box.setId(bo.getBoxId());
        box.setEnabled(bo.getEnabled());
        iPrizeFanBoxService.updateById(box);
    }

    @Override
    public void saveItem(PrizeFanItemSaveBo bo) {
        PrizeFanBox box = requireBox(bo.getBoxId());
        validateRemainQty(bo.getTotalQty(), bo.getRemainQty());
        PrizeFanItem item = new PrizeFanItem();
        BeanUtils.copyProperties(bo, item);
        if (item.getRemainQty() == null) {
            item.setRemainQty(item.getTotalQty());
        }
        if (item.getIsGift() == null) {
            item.setIsGift(0);
        }
        iPrizeFanItemService.save(item);
        refreshBoxStatus(box.getId());
    }

    @Override
    public void updateItem(PrizeFanItemUpdateBo bo) {
        PrizeFanItem existing = requireItem(bo.getId());
        if (!Objects.equals(existing.getBoxId(), bo.getBoxId())) {
            requireBox(bo.getBoxId());
        }
        validateRemainQty(bo.getTotalQty(), bo.getRemainQty());
        PrizeFanItem item = new PrizeFanItem();
        BeanUtils.copyProperties(bo, item);
        if (item.getIsGift() == null) {
            item.setIsGift(0);
        }
        iPrizeFanItemService.updateById(item);
        refreshBoxStatus(existing.getBoxId());
        if (!Objects.equals(existing.getBoxId(), bo.getBoxId())) {
            refreshBoxStatus(bo.getBoxId());
        }
    }

    @Override
    public void deleteItem(PrizeFanItemInfoBo bo) {
        PrizeFanItem item = requireItem(bo.getId());
        iPrizeFanItemService.removeById(bo.getId());
        refreshBoxStatus(item.getBoxId());
    }

    @Override
    public List<PrizeFanItemVo> listItems(PrizeFanItemListBo bo) {
        PrizeFanBox box = requireBox(bo.getBoxId());
        PrizeFanPack pack = requirePack(box.getPackId());
        List<PrizeFanItem> items = iPrizeFanItemService.list(new LambdaQueryWrapper<PrizeFanItem>()
                .eq(PrizeFanItem::getBoxId, bo.getBoxId())
                .eq(StringUtils.isNotBlank(bo.getGrade()), PrizeFanItem::getGrade, bo.getGrade())
                .like(StringUtils.isNotBlank(bo.getName()), PrizeFanItem::getName, bo.getName())
                .orderByAsc(PrizeFanItem::getGrade)
                .orderByAsc(PrizeFanItem::getId));
        return items.stream()
                .map(item -> toItemVo(item, pack.getName(), box.getBoxNo()))
                .collect(Collectors.toList());
    }

    @Override
    public List<PrizeFanDrawTierVo> listDrawTiers(PrizeFanDrawTierListBo bo) {
        requirePack(bo.getPackId());
        return listDrawTierVos(bo.getPackId(), true);
    }

    @Override
    public void saveDrawTier(PrizeFanDrawTierSaveBo bo) {
        requirePack(bo.getPackId());
        ensureDrawCountUnique(bo.getPackId(), bo.getDrawCount(), null);
        PrizeFanDrawTier tier = new PrizeFanDrawTier();
        BeanUtils.copyProperties(bo, tier);
        if (tier.getVisible() == null) {
            tier.setVisible(1);
        }
        if (tier.getSort() == null) {
            tier.setSort(bo.getDrawCount() == null ? 99 : bo.getDrawCount());
        }
        iPrizeFanDrawTierService.save(tier);
    }

    @Override
    public void updateDrawTier(PrizeFanDrawTierUpdateBo bo) {
        PrizeFanDrawTier existing = requireDrawTier(bo.getId());
        ensureDrawCountUnique(existing.getPackId(), bo.getDrawCount(), bo.getId());
        PrizeFanDrawTier tier = new PrizeFanDrawTier();
        BeanUtils.copyProperties(bo, tier);
        if (tier.getVisible() == null) {
            tier.setVisible(existing.getVisible());
        }
        if (tier.getSort() == null) {
            tier.setSort(existing.getSort());
        }
        iPrizeFanDrawTierService.updateById(tier);
    }

    @Override
    public void deleteDrawTier(PrizeFanDrawTierDeleteBo bo) {
        requireDrawTier(bo.getId());
        iPrizeFanDrawTierService.removeById(bo.getId());
    }

    private List<PrizeFanBoxVo> listBoxVos(PrizeFanBoxListBo bo, boolean withItems, boolean onlyEnabled) {
        LambdaQueryWrapper<PrizeFanBox> wrapper = new LambdaQueryWrapper<PrizeFanBox>()
                .eq(PrizeFanBox::getPackId, bo.getPackId())
                .eq(bo.getBoxNo() != null, PrizeFanBox::getBoxNo, bo.getBoxNo())
                .eq(bo.getStatus() != null, PrizeFanBox::getStatus, bo.getStatus())
                .orderByAsc(PrizeFanBox::getBoxNo);
        if (onlyEnabled) {
            wrapper.and(w -> w.eq(PrizeFanBox::getEnabled, BOX_ENABLED).or().isNull(PrizeFanBox::getEnabled));
        }
        List<PrizeFanBox> boxes = iPrizeFanBoxService.list(wrapper);
        if (CollectionUtils.isEmpty(boxes)) {
            return Collections.emptyList();
        }
        return boxes.stream().map(box -> toBoxVo(box, withItems, null)).collect(Collectors.toList());
    }

    private void createBoxesForPack(Long packId, int boxCount) {
        for (int boxNo = 1; boxNo <= boxCount; boxNo++) {
            createBox(packId, boxNo, null);
        }
    }

    private void createBox(Long packId, int boxNo, String coverImageUrl) {
        PrizeFanBox box = new PrizeFanBox();
        box.setPackId(packId);
        box.setBoxNo(boxNo);
        box.setStatus(BOX_ACTIVE);
        box.setEnabled(BOX_ENABLED);
        box.setCoverImageUrl(coverImageUrl);
        iPrizeFanBoxService.save(box);
    }

    private int getMaxBoxNo(Long packId) {
        List<PrizeFanBox> boxes = iPrizeFanBoxService.list(new LambdaQueryWrapper<PrizeFanBox>()
                .eq(PrizeFanBox::getPackId, packId)
                .orderByDesc(PrizeFanBox::getBoxNo)
                .last("limit 1"));
        if (CollectionUtils.isEmpty(boxes)) {
            return 0;
        }
        return boxes.get(0).getBoxNo() == null ? 0 : boxes.get(0).getBoxNo();
    }

    private void refreshBoxStatus(Long boxId) {
        List<PrizeFanItem> items = iPrizeFanItemService.list(new LambdaQueryWrapper<PrizeFanItem>()
                .eq(PrizeFanItem::getBoxId, boxId));
        PrizeFanBox box = new PrizeFanBox();
        box.setId(boxId);
        box.setStatus(FanDrawEngine.remainTotal(items) <= 0 ? 1 : BOX_ACTIVE);
        iPrizeFanBoxService.updateById(box);
    }

    private void validateRemainQty(Integer totalQty, Integer remainQty) {
        if (totalQty != null && remainQty != null && remainQty > totalQty) {
            throw new BizException(AppError.STOCK_NOT_ENOUGH);
        }
    }

    private PrizeFanPack requirePack(Long packId) {
        PrizeFanPack pack = iPrizeFanPackService.getById(packId);
        if (pack == null) {
            throw new BizException(AppError.PACK_NOT_FOUND);
        }
        return pack;
    }

    private PrizeFanBox requireBox(Long boxId) {
        PrizeFanBox box = iPrizeFanBoxService.getById(boxId);
        if (box == null) {
            throw new BizException(AppError.BOX_NOT_FOUND);
        }
        return box;
    }

    private PrizeFanBox requireEnabledBox(Long boxId) {
        PrizeFanBox box = requireBox(boxId);
        if (box.getEnabled() != null && !Objects.equals(box.getEnabled(), BOX_ENABLED)) {
            throw new BizException(AppError.BOX_DISABLED);
        }
        return box;
    }

    private PrizeFanItem requireItem(Long itemId) {
        PrizeFanItem item = iPrizeFanItemService.getById(itemId);
        if (item == null) {
            throw new BizException(AppError.FAN_PRIZE_ITEM_NOT_FOUND);
        }
        return item;
    }

    private IPage<PrizeFanPackVo> toPackVoPage(IPage<PrizeFanPack> iPage, boolean withBoxes) {
        List<PrizeFanPackVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (PrizeFanPack record : iPage.getRecords()) {
                voList.add(toPackVo(record, withBoxes));
            }
        }
        return PageUtil.copyPage(iPage, voList);
    }

    private PrizeFanPackVo toPackVo(PrizeFanPack pack, boolean withBoxes) {
        PrizeFanPackVo vo = new PrizeFanPackVo();
        BeanUtils.copyProperties(pack, vo);
        normalizeAllUnlockDraws(vo);
        if (withBoxes) {
            PrizeFanBoxListBo boxListBo = new PrizeFanBoxListBo();
            boxListBo.setPackId(pack.getId());
            vo.setBoxes(listBoxVos(boxListBo, false, false));
        }
        return vo;
    }

    private PrizeFanBoxVo toBoxVo(PrizeFanBox box, boolean withItems, Long userId) {
        PrizeFanBoxVo vo = new PrizeFanBoxVo();
        BeanUtils.copyProperties(box, vo);
        List<PrizeFanItem> items = iPrizeFanItemService.list(new LambdaQueryWrapper<PrizeFanItem>()
                .eq(PrizeFanItem::getBoxId, box.getId())
                .orderByAsc(PrizeFanItem::getGrade)
                .orderByAsc(PrizeFanItem::getId));
        vo.setRemainTotal(FanDrawEngine.remainTotal(items));
        PrizeFanPack pack = iPrizeFanPackService.getById(box.getPackId());
        vo.setCoverImageUrl(resolveCoverImageUrl(box.getCoverImageUrl(), items, pack));
        vo.setUserDrawCount(countUserDrawCount(userId, box.getId()));
        if (withItems) {
            String packName = pack == null ? null : pack.getName();
            vo.setItems(items.stream()
                    .map(item -> toItemVo(item, packName, box.getBoxNo()))
                    .collect(Collectors.toList()));
        }
        return vo;
    }

    private String resolveCoverImageUrl(String boxCoverImageUrl, List<PrizeFanItem> items, PrizeFanPack pack) {
        if (StringUtils.isNotBlank(boxCoverImageUrl)) {
            return boxCoverImageUrl;
        }
        if (pack != null && StringUtils.isNotBlank(pack.getImageUrl())) {
            return pack.getImageUrl();
        }
        if (CollectionUtils.isNotEmpty(items)) {
            for (PrizeFanItem item : items) {
                if (StringUtils.isNotBlank(item.getImageUrl())) {
                    return item.getImageUrl();
                }
            }
        }
        return null;
    }

    private PrizeFanItemVo toItemVo(PrizeFanItem item, String packName, Integer boxNo) {
        PrizeFanItemVo itemVo = new PrizeFanItemVo();
        BeanUtils.copyProperties(item, itemVo);
        itemVo.setPackName(packName);
        itemVo.setBoxNo(boxNo);
        return itemVo;
    }

    private List<PrizeFanDrawTierVo> listDrawTierVos(Long packId, boolean includeHidden) {
        LambdaQueryWrapper<PrizeFanDrawTier> wrapper = new LambdaQueryWrapper<PrizeFanDrawTier>()
                .eq(PrizeFanDrawTier::getPackId, packId)
                .orderByAsc(PrizeFanDrawTier::getSort)
                .orderByAsc(PrizeFanDrawTier::getDrawCount);
        if (!includeHidden) {
            wrapper.eq(PrizeFanDrawTier::getVisible, 1);
        }
        return iPrizeFanDrawTierService.list(wrapper).stream()
                .map(this::toDrawTierVo)
                .collect(Collectors.toList());
    }

    private PrizeFanDrawTierVo toDrawTierVo(PrizeFanDrawTier tier) {
        PrizeFanDrawTierVo vo = new PrizeFanDrawTierVo();
        BeanUtils.copyProperties(tier, vo);
        return vo;
    }

    private PrizeFanDrawTier requireDrawTier(Long tierId) {
        PrizeFanDrawTier tier = iPrizeFanDrawTierService.getById(tierId);
        if (tier == null) {
            throw new BizException(AppError.FAN_DRAW_TIER_NOT_FOUND);
        }
        return tier;
    }

    private void ensureDrawCountUnique(Long packId, Integer drawCount, Long excludeId) {
        LambdaQueryWrapper<PrizeFanDrawTier> wrapper = new LambdaQueryWrapper<PrizeFanDrawTier>()
                .eq(PrizeFanDrawTier::getPackId, packId)
                .eq(PrizeFanDrawTier::getDrawCount, drawCount);
        if (excludeId != null) {
            wrapper.ne(PrizeFanDrawTier::getId, excludeId);
        }
        if (iPrizeFanDrawTierService.count(wrapper) > 0) {
            throw new BizException(AppError.FAN_DRAW_TIER_DUPLICATE);
        }
    }

    private void seedDefaultDrawTiers(PrizeFanPack pack) {
        saveDefaultTier(pack.getId(), 1, pack.getPriceSingle(), 1);
        saveDefaultTier(pack.getId(), 5, multiplyPrice(pack.getPriceSingle(), 5), 2);
        saveDefaultTier(pack.getId(), 10, multiplyPrice(pack.getPriceSingle(), 10), 3);
        saveDefaultTier(pack.getId(), 0, BigDecimal.ZERO, 4);
    }

    private void saveDefaultTier(Long packId, int drawCount, BigDecimal price, int sort) {
        if (price == null) {
            return;
        }
        PrizeFanDrawTier tier = new PrizeFanDrawTier();
        tier.setPackId(packId);
        tier.setDrawCount(drawCount);
        tier.setPrice(price);
        tier.setVisible(1);
        tier.setSort(sort);
        iPrizeFanDrawTierService.save(tier);
    }

    private BigDecimal multiplyPrice(BigDecimal single, int count) {
        if (single == null) {
            return BigDecimal.ZERO;
        }
        return single.multiply(BigDecimal.valueOf(count)).setScale(2, RoundingMode.HALF_UP);
    }

    private void normalizeAllUnlockDraws(PrizeFanPackVo vo) {
        if (vo.getAllUnlockDraws() == null || vo.getAllUnlockDraws() < 1) {
            vo.setAllUnlockDraws(DEFAULT_ALL_UNLOCK_DRAWS);
        }
    }
}
