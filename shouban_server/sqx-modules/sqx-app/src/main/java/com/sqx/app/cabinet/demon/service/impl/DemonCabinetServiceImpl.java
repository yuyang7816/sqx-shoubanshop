package com.sqx.app.cabinet.demon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.cabinet.bag.db.service.ICabinetItemService;
import com.sqx.app.cabinet.bag.domain.entity.CabinetItem;
import com.sqx.app.cabinet.demon.db.service.IDemonCabinetItemService;
import com.sqx.app.cabinet.demon.domain.entity.DemonCabinetItem;
import com.sqx.app.cabinet.demon.domain.vo.DemonCabinetItemVo;
import com.sqx.app.cabinet.demon.service.DemonCabinetService;
import com.sqx.common.core.exception.BizException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class DemonCabinetServiceImpl implements DemonCabinetService {

    private static final int DEMON_STATUS_AVAILABLE = 0;
    private static final int DEMON_STATUS_CONSUMED = 1;
    private static final int CABINET_STATUS_IN_BAG = 0;

    @Resource
    private IDemonCabinetItemService iDemonCabinetItemService;
    @Resource
    private ICabinetItemService iCabinetItemService;

    @Override
    public List<DemonCabinetItemVo> list(Long userId) {
        return iDemonCabinetItemService.list(new LambdaQueryWrapper<DemonCabinetItem>()
                        .eq(DemonCabinetItem::getUserId, userId)
                        .eq(DemonCabinetItem::getStatus, DEMON_STATUS_AVAILABLE)
                        .orderByDesc(DemonCabinetItem::getStoredTime))
                .stream().map(item -> {
                    DemonCabinetItemVo vo = new DemonCabinetItemVo();
                    BeanUtils.copyProperties(item, vo);
                    return vo;
                }).collect(Collectors.toList());
    }

    @Override
    public long count(Long userId) {
        return iDemonCabinetItemService.count(new LambdaQueryWrapper<DemonCabinetItem>()
                .eq(DemonCabinetItem::getUserId, userId)
                .eq(DemonCabinetItem::getStatus, DEMON_STATUS_AVAILABLE));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int restore(Long userId, List<Long> itemIds) {
        List<Long> distinctIds = itemIds.stream().distinct().collect(Collectors.toList());
        List<DemonCabinetItem> items = iDemonCabinetItemService.listByIds(distinctIds);
        if (items.size() != distinctIds.size()) {
            throw new BizException(AppError.WELFARE_DEMON_ITEM_NOT_FOUND);
        }
        int restored = 0;
        for (DemonCabinetItem item : items) {
            if (!Objects.equals(item.getUserId(), userId)) {
                throw new BizException(AppError.WELFARE_DEMON_ITEM_NOT_OWNER);
            }
            if (!Objects.equals(item.getStatus(), DEMON_STATUS_AVAILABLE)) {
                throw new BizException(AppError.WELFARE_DEMON_ITEM_STATUS_ERROR);
            }
            item.setStatus(DEMON_STATUS_CONSUMED);
            iDemonCabinetItemService.updateById(item);

            CabinetItem cabinetItem = new CabinetItem();
            cabinetItem.setUserId(userId);
            cabinetItem.setName(item.getName());
            cabinetItem.setImageUrl(item.getImageUrl());
            cabinetItem.setGoodsType(item.getGoodsType());
            cabinetItem.setSource(2);
            cabinetItem.setStatus(CABINET_STATUS_IN_BAG);
            iCabinetItemService.save(cabinetItem);
            restored++;
        }
        return restored;
    }
}
