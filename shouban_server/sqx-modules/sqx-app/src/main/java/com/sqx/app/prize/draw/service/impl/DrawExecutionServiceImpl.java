package com.sqx.app.prize.draw.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.cabinet.bag.db.service.ICabinetItemService;
import com.sqx.app.cabinet.bag.domain.entity.CabinetItem;
import com.sqx.app.cabinet.demon.db.service.IDemonCabinetItemService;
import com.sqx.app.cabinet.demon.domain.entity.DemonCabinetItem;
import com.sqx.app.prize.draw.db.service.IDrawResultService;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;
import com.sqx.app.prize.draw.domain.entity.DrawResult;
import com.sqx.app.prize.draw.engine.FanDrawEngine;
import com.sqx.app.prize.draw.engine.PlusDrawEngine;
import com.sqx.app.prize.draw.enums.DrawResultChoice;
import com.sqx.app.prize.draw.enums.DrawType;
import com.sqx.app.prize.draw.service.DrawExecutionService;
import com.sqx.app.prize.fan.db.service.IPrizeFanBoxService;
import com.sqx.app.prize.fan.db.service.IPrizeFanItemService;
import com.sqx.app.prize.fan.domain.entity.PrizeFanBox;
import com.sqx.app.prize.fan.domain.entity.PrizeFanItem;
import com.sqx.app.prize.fan.service.FanPrizeService;
import com.sqx.app.prize.plus.db.service.IPrizePlusItemService;
import com.sqx.app.prize.plus.domain.entity.PrizePlusItem;
import com.sqx.app.prize.record.db.service.IWinRecordService;
import com.sqx.app.prize.record.domain.entity.WinRecord;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.redis.utils.RedisKeyPrefix;
import com.sqx.common.redis.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.redisson.api.RLock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DrawExecutionServiceImpl implements DrawExecutionService {

    private static final int CABINET_SOURCE_PLUS = 2;
    private static final int CABINET_SOURCE_FAN = 3;
    private static final int WIN_SOURCE_PLUS = 1;
    private static final int WIN_SOURCE_FAN = 2;
    private static final int BOX_SOLD_OUT_STATUS = 1;
    private static final int MAX_FAN_RETRY = 20;
    private static final int MAX_PLUS_RETRY = 20;

    @Resource
    private IDrawResultService iDrawResultService;
    @Resource
    private IPrizePlusItemService iPrizePlusItemService;
    @Resource
    private IPrizeFanItemService iPrizeFanItemService;
    @Resource
    private IPrizeFanBoxService iPrizeFanBoxService;
    @Resource
    private FanPrizeService fanPrizeService;
    @Resource
    private ICabinetItemService iCabinetItemService;
    @Resource
    private IDemonCabinetItemService iDemonCabinetItemService;
    @Resource
    private IWinRecordService iWinRecordService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeDraw(DrawOrder order) {
        validateDrawOrder(order);

        long existing = iDrawResultService.count(new LambdaQueryWrapper<DrawResult>()
                .eq(DrawResult::getDrawOrderId, order.getId()));
        if (existing > 0) {
            log.info("抽奖订单已开奖，幂等跳过: {}", order.getOrderNo());
            return;
        }

        DrawType drawType = DrawType.fromCode(order.getDrawType());
        List<DrawResult> results;
        if (drawType == DrawType.PLUS) {
            results = executePlusDraw(order);
        } else {
            results = executeFanDraw(order);
        }

        for (DrawResult result : results) {
            result.setIsDuplicate(isDuplicatePrize(order.getUserId(), result.getPrizeName()) ? 1 : 0);
            iDrawResultService.save(result);
            if (Objects.equals(result.getIsDuplicate(), 0)) {
                grantToCabinet(order, result);
            }
        }
    }

    private void validateDrawOrder(DrawOrder order) {
        if (order == null || order.getId() == null) {
            throw new BizException(AppError.DRAW_ORDER_NOT_FOUND);
        }
        DrawType drawType = DrawType.fromCode(order.getDrawType());
        if (drawType == null) {
            throw new BizException(AppError.DRAW_ORDER_STATUS_ERROR);
        }
        if (order.getDrawCount() == null || order.getDrawCount() <= 0) {
            throw new BizException(AppError.INVALID_DRAW_COUNT);
        }
        if (drawType == DrawType.PLUS && order.getPackId() == null) {
            throw new BizException(AppError.PACK_NOT_FOUND);
        }
        if (drawType == DrawType.FAN && order.getBoxId() == null) {
            throw new BizException(AppError.BOX_NOT_FOUND);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void grantToCabinet(DrawOrder order, DrawResult result) {
        int source = Objects.equals(order.getDrawType(), DrawType.PLUS.getCode())
                ? CABINET_SOURCE_PLUS : CABINET_SOURCE_FAN;
        CabinetItem cabinetItem = new CabinetItem();
        cabinetItem.setUserId(order.getUserId());
        cabinetItem.setName(result.getPrizeName());
        cabinetItem.setImageUrl(result.getPrizeImage());
        cabinetItem.setGoodsType(result.getGoodsType());
        cabinetItem.setSource(source);
        cabinetItem.setSourceOrderId(order.getId());
        cabinetItem.setStatus(0);
        iCabinetItemService.save(cabinetItem);

        result.setCabinetItemId(cabinetItem.getId());
        result.setUserChoice(DrawResultChoice.BUY.getCode());
        iDrawResultService.updateById(result);

        saveWinRecord(order.getUserId(), source, result.getPrizeName(), result.getPrizeImage());
    }

    @Transactional(rollbackFor = Exception.class)
    public void grantToDemonCabinet(Long userId, DrawResult result) {
        DemonCabinetItem demonItem = new DemonCabinetItem();
        demonItem.setUserId(userId);
        demonItem.setName(result.getPrizeName());
        demonItem.setImageUrl(result.getPrizeImage());
        demonItem.setGoodsType(result.getGoodsType());
        demonItem.setSourceDrawResultId(result.getId());
        demonItem.setStatus(0);
        iDemonCabinetItemService.save(demonItem);
    }

    public boolean isDuplicatePrize(Long userId, String prizeName) {
        long cabinetCount = iCabinetItemService.count(new LambdaQueryWrapper<CabinetItem>()
                .eq(CabinetItem::getUserId, userId)
                .eq(CabinetItem::getName, prizeName)
                .eq(CabinetItem::getStatus, 0));
        if (cabinetCount > 0) {
            return true;
        }
        return iDemonCabinetItemService.count(new LambdaQueryWrapper<DemonCabinetItem>()
                .eq(DemonCabinetItem::getUserId, userId)
                .eq(DemonCabinetItem::getName, prizeName)
                .eq(DemonCabinetItem::getStatus, 0)) > 0;
    }

    public void saveWinRecord(Long userId, int cabinetSource, String prizeName, String prizeImage) {
        int winSource = cabinetSource == CABINET_SOURCE_FAN ? WIN_SOURCE_FAN : WIN_SOURCE_PLUS;
        WinRecord record = new WinRecord();
        record.setUserId(userId);
        record.setSource(winSource);
        record.setPrizeName(prizeName);
        record.setPrizeImage(prizeImage);
        iWinRecordService.save(record);
    }

    private List<DrawResult> executePlusDraw(DrawOrder order) {
        String lockKey = RedisKeyPrefix.key("draw:plus:pack:" + order.getPackId());
        RLock lock = RedisUtil.getClient().getLock(lockKey);
        boolean locked = false;
        try {
            locked = lock.tryLock(3, 30, TimeUnit.SECONDS);
            if (!locked) {
                throw new BizException(AppError.DRAW_SYSTEM_BUSY);
            }
            List<PrizePlusItem> allItems = iPrizePlusItemService.list(new LambdaQueryWrapper<PrizePlusItem>()
                    .eq(PrizePlusItem::getPackId, order.getPackId()));
            Integer remainTotal = PlusDrawEngine.remainTotal(allItems);
            if (remainTotal != null && order.getDrawCount() > remainTotal) {
                throw new BizException(AppError.STOCK_NOT_ENOUGH);
            }
            List<DrawResult> results = new ArrayList<>(order.getDrawCount());
            for (int i = 0; i < order.getDrawCount(); i++) {
                PrizePlusItem won = pickAndDeductPlusItem(order.getPackId());
                if (won == null) {
                    throw new BizException(AppError.STOCK_NOT_ENOUGH);
                }
                results.add(buildResult(order, won.getName(), won.getImageUrl(), won.getGrade(),
                        won.getGoodsType()));
            }
            return results;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BizException(AppError.DRAW_SYSTEM_BUSY);
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private PrizePlusItem pickAndDeductPlusItem(Long packId) {
        for (int retry = 0; retry < MAX_PLUS_RETRY; retry++) {
            List<PrizePlusItem> pool = PlusDrawEngine.filterAvailable(iPrizePlusItemService.list(
                    new LambdaQueryWrapper<PrizePlusItem>().eq(PrizePlusItem::getPackId, packId)));
            if (CollectionUtils.isEmpty(pool)) {
                return null;
            }
            PrizePlusItem picked = PlusDrawEngine.drawOne(pool);
            if (picked == null) {
                return null;
            }
            if (picked.getStock() == null) {
                return picked;
            }
            if (iPrizePlusItemService.deductStock(picked.getId(), 1)) {
                return picked;
            }
        }
        throw new BizException(AppError.STOCK_NOT_ENOUGH);
    }

    private List<DrawResult> executeFanDraw(DrawOrder order) {
        String lockKey = RedisKeyPrefix.key("draw:fan:box:" + order.getBoxId());
        RLock lock = RedisUtil.getClient().getLock(lockKey);
        boolean locked = false;
        try {
            locked = lock.tryLock(3, 30, TimeUnit.SECONDS);
            if (!locked) {
                throw new BizException(AppError.DRAW_SYSTEM_BUSY);
            }
            List<DrawResult> results = new ArrayList<>();
            for (int i = 0; i < order.getDrawCount(); i++) {
                PrizeFanItem won = pickAndDeductFanItem(order.getBoxId());
                if (won == null) {
                    throw new BizException(AppError.BOX_SOLD_OUT);
                }
                results.add(buildResult(order, won.getName(), won.getImageUrl(), won.getGrade(), 1));
            }
            refreshBoxStatus(order.getBoxId());
            return results;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BizException(AppError.DRAW_SYSTEM_BUSY);
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private PrizeFanItem pickAndDeductFanItem(Long boxId) {
        for (int retry = 0; retry < MAX_FAN_RETRY; retry++) {
            List<PrizeFanItem> available = fanPrizeService.listAvailableItems(boxId);
            if (CollectionUtils.isEmpty(available)) {
                return null;
            }
            PrizeFanItem picked = FanDrawEngine.pickOne(available);
            if (picked == null) {
                return null;
            }
            boolean updated = iPrizeFanItemService.deductRemainQty(picked.getId(), 1);
            if (updated) {
                return picked;
            }
        }
        throw new BizException(AppError.BOX_SOLD_OUT);
    }

    private void refreshBoxStatus(Long boxId) {
        List<PrizeFanItem> items = iPrizeFanItemService.list(new LambdaQueryWrapper<PrizeFanItem>()
                .eq(PrizeFanItem::getBoxId, boxId));
        if (FanDrawEngine.remainTotal(items) <= 0) {
            PrizeFanBox box = new PrizeFanBox();
            box.setId(boxId);
            box.setStatus(BOX_SOLD_OUT_STATUS);
            iPrizeFanBoxService.updateById(box);
        }
    }

    private DrawResult buildResult(DrawOrder order, String name, String image, String grade, Integer goodsType) {
        DrawResult result = new DrawResult();
        result.setDrawOrderId(order.getId());
        result.setUserId(order.getUserId());
        result.setPrizeName(name);
        result.setPrizeImage(image);
        result.setGrade(grade);
        result.setGoodsType(goodsType == null ? 1 : goodsType);
        result.setUserChoice(DrawResultChoice.PENDING.getCode());
        return result;
    }
}
