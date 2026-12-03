package com.sqx.app.prize.plus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.prize.plus.db.service.IPrizePlusDrawTierService;
import com.sqx.app.prize.plus.db.service.IPrizePlusItemService;
import com.sqx.app.prize.plus.db.service.IPrizePlusPackService;
import com.sqx.app.prize.plus.domain.bo.*;
import com.sqx.app.prize.plus.domain.entity.PrizePlusDrawTier;
import com.sqx.app.prize.plus.domain.entity.PrizePlusItem;
import com.sqx.app.prize.plus.domain.entity.PrizePlusPack;
import com.sqx.app.prize.plus.domain.vo.PrizePlusDrawTierVo;
import com.sqx.app.prize.plus.domain.vo.PrizePlusItemVo;
import com.sqx.app.prize.plus.domain.vo.PrizePlusPackVo;
import com.sqx.app.prize.plus.domain.vo.WinBroadcastVo;
import com.sqx.app.prize.plus.service.PlusPrizeService;
import com.sqx.app.prize.draw.db.mapper.DrawResultMapper;
import com.sqx.app.prize.draw.engine.PlusDrawEngine;
import com.sqx.app.prize.plus.domain.vo.PlusWinBroadcastRow;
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
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PlusPrizeServiceImpl implements PlusPrizeService {

    private static final int ON_SHELF = 1;
    private static final BigDecimal MAX_PROBABILITY = new BigDecimal("100");
    private static final List<String> PLUS_GRADES = Arrays.asList("欧皇款", "隐藏款", "基础款");
    private static final Set<String> PLUS_GRADE_SET = new HashSet<>(PLUS_GRADES);
    private static final List<String> BROADCAST_GRADES = Arrays.asList("欧皇款", "隐藏款");

    @Resource
    private IPrizePlusPackService iPrizePlusPackService;
    @Resource
    private IPrizePlusItemService iPrizePlusItemService;
    @Resource
    private IPrizePlusDrawTierService iPrizePlusDrawTierService;
    @Resource
    private DrawResultMapper drawResultMapper;

    @Override
    public IPage<PrizePlusPackVo> page(PrizePlusPageBo bo) {
        Page<PrizePlusPack> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PrizePlusPack> wrapper = new LambdaQueryWrapper<PrizePlusPack>()
                .eq(PrizePlusPack::getStatus, ON_SHELF)
                .orderByDesc(PrizePlusPack::getSort)
                .orderByDesc(PrizePlusPack::getCreateTime);
        IPage<PrizePlusPack> iPage = iPrizePlusPackService.page(page, wrapper);
        return toPackVoPage(iPage, false);
    }

    @Override
    public PrizePlusPackVo info(PrizePlusInfoBo bo) {
        PrizePlusPack pack = getOnShelfPack(bo.getId());
        return toPackVo(pack, true, false);
    }

    @Override
    public List<WinBroadcastVo> recentWins(PrizePlusInfoBo bo) {
        getOnShelfPack(bo.getId());
        List<PlusWinBroadcastRow> rows = drawResultMapper.listRecentPlusBroadcast(bo.getId());
        if (CollectionUtils.isEmpty(rows)) {
            return Collections.emptyList();
        }
        return rows.stream()
                .filter(row -> BROADCAST_GRADES.contains(row.getGrade()))
                .map(row -> {
                    WinBroadcastVo vo = new WinBroadcastVo();
                    vo.setUserName(maskUserName(row.getUserName()));
                    vo.setGrade(row.getGrade());
                    vo.setCreateTime(row.getCreateTime());
                    return vo;
                })
                .collect(Collectors.toList());
    }

    private String maskUserName(String userName) {
        if (StringUtils.isBlank(userName)) {
            return "**";
        }
        String value = userName.trim();
        if (value.length() == 1) {
            return "*";
        }
        if (value.length() == 2) {
            return value.charAt(0) + "*";
        }
        StringBuilder masked = new StringBuilder();
        masked.append(value.charAt(0));
        for (int i = 1; i < value.length() - 1; i++) {
            masked.append('*');
        }
        masked.append(value.charAt(value.length() - 1));
        return masked.toString();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePack(PrizePlusPackSaveBo bo) {
        PrizePlusPack pack = new PrizePlusPack();
        BeanUtils.copyProperties(bo, pack);
        pack.setStatus(ON_SHELF);
        if (pack.getSort() == null) {
            pack.setSort(0);
        }
        if (pack.getPackType() == null) {
            pack.setPackType(0);
        }
        if (pack.getPlusCoinCost() == null) {
            pack.setPlusCoinCost(0);
        }
        iPrizePlusPackService.save(pack);
        seedDefaultDrawTiers(pack);
    }

    @Override
    public void updatePack(PrizePlusPackUpdateBo bo) {
        requirePack(bo.getId());
        PrizePlusPack pack = new PrizePlusPack();
        BeanUtils.copyProperties(bo, pack);
        iPrizePlusPackService.updateById(pack);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePack(PrizePlusInfoBo bo) {
        requirePack(bo.getId());
        iPrizePlusDrawTierService.remove(new LambdaQueryWrapper<PrizePlusDrawTier>()
                .eq(PrizePlusDrawTier::getPackId, bo.getId()));
        iPrizePlusItemService.remove(new LambdaQueryWrapper<PrizePlusItem>()
                .eq(PrizePlusItem::getPackId, bo.getId()));
        iPrizePlusPackService.removeById(bo.getId());
    }

    @Override
    public void updatePackShelf(PrizePlusPackShelfBo bo) {
        requirePack(bo.getId());
        PrizePlusPack pack = new PrizePlusPack();
        pack.setId(bo.getId());
        pack.setStatus(bo.getStatus());
        iPrizePlusPackService.updateById(pack);
    }

    @Override
    public IPage<PrizePlusPackVo> adminPage(PrizePlusPageBo bo) {
        Page<PrizePlusPack> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PrizePlusPack> wrapper = new LambdaQueryWrapper<PrizePlusPack>()
                .like(StringUtils.isNotBlank(bo.getName()), PrizePlusPack::getName, bo.getName())
                .eq(bo.getStatus() != null, PrizePlusPack::getStatus, bo.getStatus())
                .orderByDesc(PrizePlusPack::getSort)
                .orderByDesc(PrizePlusPack::getCreateTime);
        return toPackVoPage(iPrizePlusPackService.page(page, wrapper), false);
    }

    @Override
    public PrizePlusPackVo adminInfo(PrizePlusInfoBo bo) {
        PrizePlusPack pack = requirePack(bo.getId());
        return toPackVo(pack, true, true);
    }

    @Override
    public void saveItem(PrizePlusItemSaveBo bo) {
        requirePack(bo.getPackId());
        validateGrade(bo.getGrade());
        validateProbabilityForPack(bo.getPackId(), bo.getProbability(), null);
        PrizePlusItem item = new PrizePlusItem();
        BeanUtils.copyProperties(bo, item);
        if (item.getGoodsType() == null) {
            item.setGoodsType(1);
        }
        iPrizePlusItemService.save(item);
    }

    @Override
    public void updateItem(PrizePlusItemUpdateBo bo) {
        PrizePlusItem existing = requireItem(bo.getId());
        if (!Objects.equals(existing.getPackId(), bo.getPackId())) {
            requirePack(bo.getPackId());
        }
        validateGrade(bo.getGrade());
        validateProbabilityForPack(bo.getPackId(), bo.getProbability(), bo.getId());
        PrizePlusItem item = new PrizePlusItem();
        BeanUtils.copyProperties(bo, item);
        iPrizePlusItemService.updateById(item);
    }

    @Override
    public void deleteItem(PrizePlusItemInfoBo bo) {
        requireItem(bo.getId());
        iPrizePlusItemService.removeById(bo.getId());
    }

    @Override
    public List<PrizePlusItemVo> listItems(PrizePlusItemListBo bo) {
        PrizePlusPack pack = requirePack(bo.getPackId());
        List<PrizePlusItem> items = iPrizePlusItemService.list(new LambdaQueryWrapper<PrizePlusItem>()
                .eq(PrizePlusItem::getPackId, bo.getPackId())
                .eq(StringUtils.isNotBlank(bo.getGrade()), PrizePlusItem::getGrade, bo.getGrade())
                .like(StringUtils.isNotBlank(bo.getName()), PrizePlusItem::getName, bo.getName()));
        sortPlusItems(items);
        return items.stream()
                .map(item -> toItemVo(item, pack.getName()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveProbability(PrizePlusProbabilitySaveBo bo) {
        requirePack(bo.getPackId());
        List<PrizePlusItem> existingItems = iPrizePlusItemService.list(new LambdaQueryWrapper<PrizePlusItem>()
                .eq(PrizePlusItem::getPackId, bo.getPackId()));
        Map<Long, PrizePlusItem> itemMap = existingItems.stream()
                .collect(Collectors.toMap(PrizePlusItem::getId, Function.identity()));
        BigDecimal total = BigDecimal.ZERO;
        for (PrizePlusProbabilitySaveBo.ProbabilityItem entry : bo.getItems()) {
            PrizePlusItem existing = itemMap.get(entry.getId());
            if (existing == null || !Objects.equals(existing.getPackId(), bo.getPackId())) {
                throw new BizException(AppError.PLUS_PRIZE_ITEM_NOT_FOUND);
            }
            if (entry.getProbability() != null && entry.getProbability().compareTo(BigDecimal.ZERO) > 0) {
                total = total.add(entry.getProbability());
            }
        }
        if (total.compareTo(MAX_PROBABILITY) > 0) {
            throw new BizException(AppError.PLUS_PROBABILITY_EXCEED);
        }
        for (PrizePlusProbabilitySaveBo.ProbabilityItem entry : bo.getItems()) {
            PrizePlusItem item = new PrizePlusItem();
            item.setId(entry.getId());
            item.setProbability(entry.getProbability());
            iPrizePlusItemService.updateById(item);
        }
    }

    public PrizePlusPack getOnShelfPack(Long packId) {
        PrizePlusPack pack = iPrizePlusPackService.getById(packId);
        if (pack == null || !Objects.equals(pack.getStatus(), ON_SHELF)) {
            throw new BizException(AppError.PACK_NOT_FOUND);
        }
        return pack;
    }

    private PrizePlusPack requirePack(Long packId) {
        PrizePlusPack pack = iPrizePlusPackService.getById(packId);
        if (pack == null) {
            throw new BizException(AppError.PACK_NOT_FOUND);
        }
        return pack;
    }

    private PrizePlusItem requireItem(Long itemId) {
        PrizePlusItem item = iPrizePlusItemService.getById(itemId);
        if (item == null) {
            throw new BizException(AppError.PLUS_PRIZE_ITEM_NOT_FOUND);
        }
        return item;
    }

    private void validateGrade(String grade) {
        if (!PLUS_GRADE_SET.contains(grade)) {
            throw new BizException(AppError.PLUS_GRADE_INVALID);
        }
    }

    private int gradeOrder(String grade) {
        int index = PLUS_GRADES.indexOf(grade);
        return index >= 0 ? index : 99;
    }

    private void sortPlusItems(List<PrizePlusItem> items) {
        items.sort(Comparator
                .comparing((PrizePlusItem item) -> gradeOrder(item.getGrade()))
                .thenComparing(PrizePlusItem::getId, Comparator.nullsLast(Long::compareTo)));
    }

    private void validateProbabilityForPack(Long packId, BigDecimal newProbability, Long excludeItemId) {
        List<PrizePlusItem> items = iPrizePlusItemService.list(new LambdaQueryWrapper<PrizePlusItem>()
                .eq(PrizePlusItem::getPackId, packId));
        BigDecimal total = BigDecimal.ZERO;
        for (PrizePlusItem item : items) {
            if (excludeItemId != null && Objects.equals(item.getId(), excludeItemId)) {
                continue;
            }
            if (item.getProbability() != null && item.getProbability().compareTo(BigDecimal.ZERO) > 0) {
                total = total.add(item.getProbability());
            }
        }
        if (newProbability != null && newProbability.compareTo(BigDecimal.ZERO) > 0) {
            total = total.add(newProbability);
        }
        if (total.compareTo(MAX_PROBABILITY) > 0) {
            throw new BizException(AppError.PLUS_PROBABILITY_EXCEED);
        }
    }

    private IPage<PrizePlusPackVo> toPackVoPage(IPage<PrizePlusPack> iPage, boolean withItems) {
        List<PrizePlusPackVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (PrizePlusPack record : iPage.getRecords()) {
                voList.add(toPackVo(record, withItems));
            }
        }
        return PageUtil.copyPage(iPage, voList);
    }

    private PrizePlusPackVo toPackVo(PrizePlusPack pack, boolean withItems) {
        return toPackVo(pack, withItems, false);
    }

    private PrizePlusPackVo toPackVo(PrizePlusPack pack, boolean withItems, boolean includeHiddenTiers) {
        PrizePlusPackVo vo = new PrizePlusPackVo();
        BeanUtils.copyProperties(pack, vo);
        if (withItems) {
            List<PrizePlusItem> items = iPrizePlusItemService.list(new LambdaQueryWrapper<PrizePlusItem>()
                    .eq(PrizePlusItem::getPackId, pack.getId()));
            sortPlusItems(items);
            vo.setItems(items.stream()
                    .map(item -> toItemVo(item, pack.getName()))
                    .collect(Collectors.toList()));
            vo.setRemainTotal(PlusDrawEngine.remainTotal(items));
            vo.setDrawTiers(listDrawTierVos(pack.getId(), includeHiddenTiers));
        }
        return vo;
    }

    private PrizePlusItemVo toItemVo(PrizePlusItem item, String packName) {
        PrizePlusItemVo itemVo = new PrizePlusItemVo();
        BeanUtils.copyProperties(item, itemVo);
        itemVo.setPackName(packName);
        return itemVo;
    }

    @Override
    public List<PrizePlusDrawTierVo> listDrawTiers(PrizePlusDrawTierListBo bo) {
        requirePack(bo.getPackId());
        return listDrawTierVos(bo.getPackId(), true);
    }

    @Override
    public void saveDrawTier(PrizePlusDrawTierSaveBo bo) {
        requirePack(bo.getPackId());
        ensureDrawCountUnique(bo.getPackId(), bo.getDrawCount(), null);
        PrizePlusDrawTier tier = new PrizePlusDrawTier();
        BeanUtils.copyProperties(bo, tier);
        if (tier.getVisible() == null) {
            tier.setVisible(1);
        }
        if (tier.getSort() == null) {
            tier.setSort(bo.getDrawCount());
        }
        iPrizePlusDrawTierService.save(tier);
    }

    @Override
    public void updateDrawTier(PrizePlusDrawTierUpdateBo bo) {
        PrizePlusDrawTier existing = requireDrawTier(bo.getId());
        ensureDrawCountUnique(existing.getPackId(), bo.getDrawCount(), bo.getId());
        PrizePlusDrawTier tier = new PrizePlusDrawTier();
        BeanUtils.copyProperties(bo, tier);
        if (tier.getVisible() == null) {
            tier.setVisible(existing.getVisible());
        }
        if (tier.getSort() == null) {
            tier.setSort(existing.getSort());
        }
        iPrizePlusDrawTierService.updateById(tier);
    }

    @Override
    public void deleteDrawTier(PrizePlusDrawTierDeleteBo bo) {
        requireDrawTier(bo.getId());
        iPrizePlusDrawTierService.removeById(bo.getId());
    }

    private List<PrizePlusDrawTierVo> listDrawTierVos(Long packId, boolean includeHidden) {
        LambdaQueryWrapper<PrizePlusDrawTier> wrapper = new LambdaQueryWrapper<PrizePlusDrawTier>()
                .eq(PrizePlusDrawTier::getPackId, packId)
                .orderByAsc(PrizePlusDrawTier::getSort)
                .orderByAsc(PrizePlusDrawTier::getDrawCount);
        if (!includeHidden) {
            wrapper.eq(PrizePlusDrawTier::getVisible, 1);
        }
        return iPrizePlusDrawTierService.list(wrapper).stream()
                .map(this::toDrawTierVo)
                .collect(Collectors.toList());
    }

    private PrizePlusDrawTierVo toDrawTierVo(PrizePlusDrawTier tier) {
        PrizePlusDrawTierVo vo = new PrizePlusDrawTierVo();
        BeanUtils.copyProperties(tier, vo);
        return vo;
    }

    private PrizePlusDrawTier requireDrawTier(Long tierId) {
        PrizePlusDrawTier tier = iPrizePlusDrawTierService.getById(tierId);
        if (tier == null) {
            throw new BizException(AppError.PLUS_DRAW_TIER_NOT_FOUND);
        }
        return tier;
    }

    private void ensureDrawCountUnique(Long packId, Integer drawCount, Long excludeId) {
        LambdaQueryWrapper<PrizePlusDrawTier> wrapper = new LambdaQueryWrapper<PrizePlusDrawTier>()
                .eq(PrizePlusDrawTier::getPackId, packId)
                .eq(PrizePlusDrawTier::getDrawCount, drawCount);
        if (excludeId != null) {
            wrapper.ne(PrizePlusDrawTier::getId, excludeId);
        }
        if (iPrizePlusDrawTierService.count(wrapper) > 0) {
            throw new BizException(AppError.PLUS_DRAW_TIER_DUPLICATE);
        }
    }

    private void seedDefaultDrawTiers(PrizePlusPack pack) {
        int sort = 1;
        saveDefaultTier(pack.getId(), 1, pack.getPriceSingle(), sort++);
        if (pack.getPriceFive() != null) {
            saveDefaultTier(pack.getId(), 5, pack.getPriceFive(), sort++);
        }
        if (pack.getPriceTen() != null) {
            saveDefaultTier(pack.getId(), 10, pack.getPriceTen(), sort++);
        }
        saveDefaultTier(pack.getId(), 12, calcDefaultTwelvePrice(pack), sort);
    }

    private void saveDefaultTier(Long packId, int drawCount, BigDecimal price, int sort) {
        if (price == null) {
            return;
        }
        PrizePlusDrawTier tier = new PrizePlusDrawTier();
        tier.setPackId(packId);
        tier.setDrawCount(drawCount);
        tier.setPrice(price);
        tier.setVisible(1);
        tier.setSort(sort);
        iPrizePlusDrawTierService.save(tier);
    }

    private BigDecimal calcDefaultTwelvePrice(PrizePlusPack pack) {
        if (pack.getPriceSingle() == null) {
            return BigDecimal.ZERO;
        }
        return pack.getPriceSingle()
                .multiply(new BigDecimal("12"))
                .multiply(new BigDecimal("0.95"))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
