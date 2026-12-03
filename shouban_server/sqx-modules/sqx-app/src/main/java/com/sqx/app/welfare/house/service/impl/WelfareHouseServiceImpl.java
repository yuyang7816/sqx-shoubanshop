package com.sqx.app.welfare.house.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.cabinet.bag.db.service.ICabinetItemService;
import com.sqx.app.cabinet.bag.domain.entity.CabinetItem;
import com.sqx.app.cabinet.bag.enums.CabinetItemSource;
import com.sqx.app.cabinet.demon.db.service.IDemonCabinetItemService;
import com.sqx.app.cabinet.demon.domain.entity.DemonCabinetItem;
import com.sqx.app.prize.record.db.service.IWinRecordService;
import com.sqx.app.prize.record.domain.entity.WinRecord;
import com.sqx.app.prize.record.enums.WinRecordSource;
import com.sqx.app.welfare.house.db.service.IWelfareHouseJoinService;
import com.sqx.app.welfare.house.db.service.IWelfareHousePrizeService;
import com.sqx.app.welfare.house.db.service.IWelfareHouseService;
import com.sqx.app.welfare.house.domain.bo.*;
import com.sqx.app.welfare.house.domain.entity.WelfareHouse;
import com.sqx.app.welfare.house.domain.entity.WelfareHouseJoin;
import com.sqx.app.welfare.house.domain.entity.WelfareHousePrize;
import com.sqx.app.welfare.house.domain.vo.WelfareHouseParticipantVo;
import com.sqx.app.welfare.house.domain.vo.WelfareHousePrizeVo;
import com.sqx.app.welfare.house.domain.vo.WelfareHouseVo;
import com.sqx.app.welfare.house.engine.WelfareHouseDrawEngine;
import com.sqx.app.welfare.house.service.WelfareHouseService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class WelfareHouseServiceImpl implements WelfareHouseService {

    private static final int HOUSE_TYPE_OFFICIAL = 1;
    private static final int HOUSE_TYPE_PLAYER = 2;
    private static final int ROOM_TYPE_NO_PASSWORD = 1;
    private static final int ROOM_TYPE_PASSWORD = 2;
    private static final int OPEN_TYPE_TIMED = 1;
    private static final int STATUS_DRAFT = 0;
    private static final int STATUS_RUNNING = 1;
    private static final int STATUS_ENDED = 2;
    private static final DateTimeFormatter DRAW_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int DEMON_STATUS_AVAILABLE = 0;
    private static final int DEMON_STATUS_CONSUMED = 1;
    private static final int CABINET_STATUS_IN_BAG = 0;
    private static final int WIN_SOURCE_HOUSE = WinRecordSource.HOUSE.getCode();

    @Resource
    private IWelfareHouseService iWelfareHouseService;
    @Resource
    private IWelfareHousePrizeService iWelfareHousePrizeService;
    @Resource
    private IWelfareHouseJoinService iWelfareHouseJoinService;
    @Resource
    private IDemonCabinetItemService iDemonCabinetItemService;
    @Resource
    private ICabinetItemService iCabinetItemService;
    @Resource
    private IWinRecordService iWinRecordService;
    @Resource
    private IUserService iUserService;
    @Resource
    @Lazy
    private WelfareHouseService self;

    @Override
    public IPage<WelfareHouseVo> page(Long userId, WelfareHousePageBo bo) {
        self.drawDueTimedHouses();
        Page<WelfareHouse> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<WelfareHouse> wrapper = buildPageWrapper(userId, bo.getType());
        IPage<WelfareHouse> iPage = iWelfareHouseService.page(page, wrapper);
        Set<Long> joinedHouseIds = loadJoinedHouseIds(userId, iPage.getRecords());
        List<WelfareHouseVo> voList = iPage.getRecords().stream()
                .map(house -> toVo(house, true, joinedHouseIds.contains(house.getId()), false))
                .collect(Collectors.toList());
        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public WelfareHouseVo info(Long userId, WelfareHouseInfoBo bo) {
        self.autoDrawHouseIfDue(bo.getId());
        WelfareHouse house = requireHouse(bo.getId());
        boolean joined = userId != null && iWelfareHouseJoinService.count(new LambdaQueryWrapper<WelfareHouseJoin>()
                .eq(WelfareHouseJoin::getHouseId, house.getId())
                .eq(WelfareHouseJoin::getUserId, userId)) > 0;
        WelfareHouseVo vo = toVo(house, true, joined, false);
        vo.setParticipants(loadParticipants(house.getId()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WelfareHouseVo create(Long userId, WelfareHouseCreateBo bo) {
        List<Long> demonItemIds = bo.getDemonItemIds().stream().distinct().collect(Collectors.toList());
        List<DemonCabinetItem> demonItems = iDemonCabinetItemService.listByIds(demonItemIds);
        if (demonItems.size() != demonItemIds.size()) {
            throw new BizException(AppError.WELFARE_DEMON_ITEM_NOT_FOUND);
        }
        for (DemonCabinetItem item : demonItems) {
            if (!Objects.equals(item.getUserId(), userId)) {
                throw new BizException(AppError.WELFARE_DEMON_ITEM_NOT_OWNER);
            }
            if (!Objects.equals(item.getStatus(), DEMON_STATUS_AVAILABLE)) {
                throw new BizException(AppError.WELFARE_DEMON_ITEM_STATUS_ERROR);
            }
        }
        for (DemonCabinetItem item : demonItems) {
            item.setStatus(DEMON_STATUS_CONSUMED);
            iDemonCabinetItemService.updateById(item);
        }
        int roomType = bo.getRoomType() == null ? ROOM_TYPE_NO_PASSWORD : bo.getRoomType();
        int openType = bo.getOpenType() == null ? OPEN_TYPE_TIMED : bo.getOpenType();
        LocalDateTime drawTime = resolveDrawTime(openType, bo.getDrawTime());
        String roomPassword = resolveRoomPassword(roomType, bo.getRoomPassword());

        WelfareHouse house = new WelfareHouse();
        house.setName(bo.getName());
        house.setIntro(bo.getIntro());
        house.setHouseType(HOUSE_TYPE_PLAYER);
        house.setRoomType(roomType);
        house.setRoomPassword(roomPassword);
        house.setOpenType(openType);
        house.setDrawTime(drawTime);
        house.setCreatorId(userId);
        house.setPrizeCount(demonItems.size());
        house.setJoinCount(0);
        house.setTotalValue(BigDecimal.valueOf(demonItems.size() * 100L));
        house.setStatus(STATUS_RUNNING);
        iWelfareHouseService.save(house);

        List<WelfareHousePrize> prizes = new ArrayList<>();
        for (DemonCabinetItem item : demonItems) {
            WelfareHousePrize prize = new WelfareHousePrize();
            prize.setHouseId(house.getId());
            prize.setDemonItemId(item.getId());
            prize.setPrizeName(item.getName());
            prize.setPrizeImage(item.getImageUrl());
            prizes.add(prize);
        }
        iWelfareHousePrizeService.saveBatch(prizes);

        return toVo(house, true, false, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void join(Long userId, WelfareHouseJoinBo bo) {
        WelfareHouse house = requireHouse(bo.getHouseId());
        if (!Objects.equals(house.getStatus(), STATUS_RUNNING)) {
            throw new BizException(AppError.WELFARE_HOUSE_NOT_RUNNING);
        }
        if (house.getCreatorId() != null && Objects.equals(house.getCreatorId(), userId)) {
            throw new BizException(AppError.WELFARE_HOUSE_CREATOR_CANNOT_JOIN);
        }
        long joined = iWelfareHouseJoinService.count(new LambdaQueryWrapper<WelfareHouseJoin>()
                .eq(WelfareHouseJoin::getHouseId, house.getId())
                .eq(WelfareHouseJoin::getUserId, userId));
        if (joined > 0) {
            throw new BizException(AppError.WELFARE_HOUSE_ALREADY_JOINED);
        }
        validateJoinPassword(house, bo.getRoomPassword());
        WelfareHouseJoin record = new WelfareHouseJoin();
        record.setHouseId(house.getId());
        record.setUserId(userId);
        record.setIsWinner(0);
        iWelfareHouseJoinService.save(record);
        house.setJoinCount(house.getJoinCount() == null ? 1 : house.getJoinCount() + 1);
        iWelfareHouseService.updateById(house);
    }

    @Override
    public IPage<WelfareHouseVo> myCreated(Long userId, WelfareHouseMyCreatedBo bo) {
        self.drawDueTimedHouses();
        Page<WelfareHouse> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        IPage<WelfareHouse> iPage = iWelfareHouseService.page(page, new LambdaQueryWrapper<WelfareHouse>()
                .eq(WelfareHouse::getCreatorId, userId)
                .orderByDesc(WelfareHouse::getCreateTime));
        Set<Long> joinedHouseIds = loadJoinedHouseIds(userId, iPage.getRecords());
        List<WelfareHouseVo> voList = iPage.getRecords().stream()
                .map(house -> toVo(house, true, joinedHouseIds.contains(house.getId()), false))
                .collect(Collectors.toList());
        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WelfareHouseVo drawByCreator(Long userId, WelfareHouseDrawBo bo) {
        WelfareHouse house = requireHouse(bo.getHouseId());
        if (!Objects.equals(house.getHouseType(), HOUSE_TYPE_PLAYER)) {
            throw new BizException(AppError.WELFARE_HOUSE_NOT_CREATOR);
        }
        if (!Objects.equals(house.getCreatorId(), userId)) {
            throw new BizException(AppError.WELFARE_HOUSE_NOT_CREATOR);
        }
        executeDraw(house);
        return toVo(requireHouse(house.getId()), true, true, false);
    }

    @Override
    public IPage<WelfareHouseVo> adminPage(WelfareHouseAdminPageBo bo) {
        Page<WelfareHouse> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<WelfareHouse> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(bo.getName())) {
            wrapper.like(WelfareHouse::getName, bo.getName().trim());
        }
        if (bo.getHouseType() != null) {
            wrapper.eq(WelfareHouse::getHouseType, bo.getHouseType());
        }
        if (bo.getStatus() != null) {
            wrapper.eq(WelfareHouse::getStatus, bo.getStatus());
        }
        wrapper.orderByDesc(WelfareHouse::getCreateTime);
        IPage<WelfareHouse> iPage = iWelfareHouseService.page(page, wrapper);
        Map<Long, UserEntity> creatorMap = loadCreatorMap(iPage.getRecords());
        List<WelfareHouseVo> voList = iPage.getRecords().stream()
                .map(house -> {
                    WelfareHouseVo vo = toVo(house, false, false, true);
                    fillCreatorInfo(vo, creatorMap.get(house.getCreatorId()));
                    return vo;
                })
                .collect(Collectors.toList());
        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public WelfareHouseVo adminInfo(WelfareHouseInfoBo bo) {
        WelfareHouse house = requireHouse(bo.getId());
        WelfareHouseVo vo = toVo(house, true, false, true);
        if (house.getCreatorId() != null) {
            UserEntity creator = iUserService.getById(house.getCreatorId());
            fillCreatorInfo(vo, creator);
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WelfareHouseVo adminSave(WelfareHouseAdminSaveBo bo) {
        if (CollectionUtils.isEmpty(bo.getPrizes())) {
            throw new BizException(AppError.WELFARE_HOUSE_NO_PRIZE);
        }
        int status = bo.getStatus() == null ? STATUS_RUNNING : bo.getStatus();
        if (status != STATUS_DRAFT && status != STATUS_RUNNING) {
            status = STATUS_RUNNING;
        }
        WelfareHouse house = new WelfareHouse();
        house.setName(bo.getName());
        house.setIntro(bo.getIntro());
        house.setHouseType(HOUSE_TYPE_OFFICIAL);
        house.setCreatorId(null);
        house.setPrizeCount(bo.getPrizes().size());
        house.setJoinCount(0);
        house.setTotalValue(BigDecimal.valueOf(bo.getPrizes().size() * 100L));
        house.setStatus(status);
        iWelfareHouseService.save(house);

        List<WelfareHousePrize> prizes = bo.getPrizes().stream().map(item -> {
            WelfareHousePrize prize = new WelfareHousePrize();
            prize.setHouseId(house.getId());
            prize.setPrizeName(item.getPrizeName());
            prize.setPrizeImage(item.getPrizeImage());
            return prize;
        }).collect(Collectors.toList());
        iWelfareHousePrizeService.saveBatch(prizes);
        WelfareHouseInfoBo infoBo = new WelfareHouseInfoBo();
        infoBo.setId(house.getId());
        return adminInfo(infoBo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminUpdate(WelfareHouseAdminUpdateBo bo) {
        WelfareHouse house = requireHouse(bo.getId());
        if (Objects.equals(house.getStatus(), STATUS_ENDED)) {
            throw new BizException(AppError.WELFARE_HOUSE_ALREADY_ENDED);
        }
        if (StringUtils.isNotBlank(bo.getName())) {
            house.setName(bo.getName());
        }
        if (bo.getIntro() != null) {
            house.setIntro(bo.getIntro());
        }
        if (bo.getStatus() != null && !Objects.equals(house.getStatus(), STATUS_ENDED)) {
            if (bo.getStatus() == STATUS_DRAFT || bo.getStatus() == STATUS_RUNNING) {
                house.setStatus(bo.getStatus());
            }
        }
        iWelfareHouseService.updateById(house);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminDelete(WelfareHouseInfoBo bo) {
        WelfareHouse house = requireHouse(bo.getId());
        if (!Objects.equals(house.getStatus(), STATUS_DRAFT)) {
            throw new BizException(AppError.WELFARE_HOUSE_CANNOT_DELETE);
        }
        iWelfareHousePrizeService.remove(new LambdaQueryWrapper<WelfareHousePrize>()
                .eq(WelfareHousePrize::getHouseId, house.getId()));
        iWelfareHouseJoinService.remove(new LambdaQueryWrapper<WelfareHouseJoin>()
                .eq(WelfareHouseJoin::getHouseId, house.getId()));
        iWelfareHouseService.removeById(house.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WelfareHouseVo adminDraw(WelfareHouseAdminDrawBo bo) {
        WelfareHouse house = requireHouse(bo.getId());
        executeDraw(house);
        WelfareHouseInfoBo infoBo = new WelfareHouseInfoBo();
        infoBo.setId(house.getId());
        return adminInfo(infoBo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void drawDueTimedHouses() {
        List<WelfareHouse> dueHouses = iWelfareHouseService.list(new LambdaQueryWrapper<WelfareHouse>()
                .eq(WelfareHouse::getStatus, STATUS_RUNNING)
                .eq(WelfareHouse::getOpenType, OPEN_TYPE_TIMED)
                .isNotNull(WelfareHouse::getDrawTime)
                .le(WelfareHouse::getDrawTime, LocalDateTime.now()));
        for (WelfareHouse house : dueHouses) {
            tryAutoDrawIfDue(house);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoDrawHouseIfDue(Long houseId) {
        tryAutoDrawIfDue(requireHouse(houseId));
    }

    private void tryAutoDrawIfDue(WelfareHouse house) {
        if (house == null || !Objects.equals(house.getStatus(), STATUS_RUNNING)) {
            return;
        }
        if (!Objects.equals(house.getOpenType(), OPEN_TYPE_TIMED)) {
            return;
        }
        if (house.getDrawTime() == null || house.getDrawTime().isAfter(LocalDateTime.now())) {
            return;
        }
        try {
            executeDraw(house);
        } catch (BizException e) {
            log.warn("赏屋{}自动开奖失败: {}", house.getId(), e.getMessage());
        }
    }

    private LocalDateTime resolveDrawTime(int openType, String drawTimeText) {
        if (!Objects.equals(openType, OPEN_TYPE_TIMED)) {
            return null;
        }
        if (StringUtils.isBlank(drawTimeText)) {
            throw new BizException(AppError.WELFARE_HOUSE_DRAW_TIME_REQUIRED);
        }
        LocalDateTime drawTime = parseDrawTime(drawTimeText);
        if (drawTime == null || !drawTime.isAfter(LocalDateTime.now())) {
            throw new BizException(AppError.WELFARE_HOUSE_DRAW_TIME_INVALID);
        }
        return drawTime;
    }

    private String resolveRoomPassword(int roomType, String roomPassword) {
        if (!Objects.equals(roomType, ROOM_TYPE_PASSWORD)) {
            return null;
        }
        String normalized = StringUtils.trimToEmpty(roomPassword);
        if (StringUtils.isBlank(normalized)) {
            throw new BizException(AppError.WELFARE_HOUSE_PASSWORD_REQUIRED);
        }
        return normalized;
    }

    private void validateJoinPassword(WelfareHouse house, String roomPassword) {
        if (!Objects.equals(house.getRoomType(), ROOM_TYPE_PASSWORD)) {
            return;
        }
        String normalized = StringUtils.trimToEmpty(roomPassword);
        if (StringUtils.isBlank(normalized)) {
            throw new BizException(AppError.WELFARE_HOUSE_PASSWORD_REQUIRED);
        }
        if (!StringUtils.equals(house.getRoomPassword(), normalized)) {
            throw new BizException(AppError.WELFARE_HOUSE_PASSWORD_ERROR);
        }
    }

    private LocalDateTime parseDrawTime(String drawTimeText) {
        String normalized = drawTimeText.trim().replace('T', ' ');
        try {
            return LocalDateTime.parse(normalized, DRAW_TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new BizException(AppError.WELFARE_HOUSE_DRAW_TIME_INVALID);
        }
    }

    private void executeDraw(WelfareHouse house) {
        if (!Objects.equals(house.getStatus(), STATUS_RUNNING)) {
            throw new BizException(AppError.WELFARE_HOUSE_NOT_RUNNING);
        }
        List<WelfareHouseJoin> joins = iWelfareHouseJoinService.list(new LambdaQueryWrapper<WelfareHouseJoin>()
                .eq(WelfareHouseJoin::getHouseId, house.getId()));
        if (CollectionUtils.isEmpty(joins)) {
            refundPrizesAndClose(house);
            return;
        }
        List<WelfareHousePrize> prizes = iWelfareHousePrizeService.list(new LambdaQueryWrapper<WelfareHousePrize>()
                .eq(WelfareHousePrize::getHouseId, house.getId()));
        if (CollectionUtils.isEmpty(prizes)) {
            throw new BizException(AppError.WELFARE_HOUSE_NO_PRIZE);
        }
        List<Long> participantIds = joins.stream()
                .map(WelfareHouseJoin::getUserId)
                .distinct()
                .collect(Collectors.toList());
        List<Long> winnerIds = WelfareHouseDrawEngine.assignWinners(participantIds, prizes.size());
        Set<Long> winnerUserIds = new HashSet<>();
        for (int i = 0; i < prizes.size(); i++) {
            WelfareHousePrize prize = prizes.get(i);
            Long winnerId = winnerIds.get(i);
            prize.setWinnerUserId(winnerId);
            iWelfareHousePrizeService.updateById(prize);
            winnerUserIds.add(winnerId);

            CabinetItem cabinetItem = new CabinetItem();
            cabinetItem.setUserId(winnerId);
            cabinetItem.setName(prize.getPrizeName());
            cabinetItem.setImageUrl(prize.getPrizeImage());
            cabinetItem.setGoodsType(1);
            cabinetItem.setSource(CabinetItemSource.HOUSE.getCode());
            cabinetItem.setStatus(CABINET_STATUS_IN_BAG);
            iCabinetItemService.save(cabinetItem);

            WinRecord winRecord = new WinRecord();
            winRecord.setUserId(winnerId);
            winRecord.setSource(WIN_SOURCE_HOUSE);
            winRecord.setPrizeName(prize.getPrizeName());
            winRecord.setPrizeImage(prize.getPrizeImage());
            iWinRecordService.save(winRecord);
        }
        for (WelfareHouseJoin join : joins) {
            if (winnerUserIds.contains(join.getUserId())) {
                join.setIsWinner(1);
                iWelfareHouseJoinService.updateById(join);
            }
        }
        house.setStatus(STATUS_ENDED);
        iWelfareHouseService.updateById(house);
    }

    /** 无参与者时结束赏屋；玩家赏屋将魔王柜赏品退回创建者 */
    private void refundPrizesAndClose(WelfareHouse house) {
        List<WelfareHousePrize> prizes = iWelfareHousePrizeService.list(new LambdaQueryWrapper<WelfareHousePrize>()
                .eq(WelfareHousePrize::getHouseId, house.getId()));
        if (Objects.equals(house.getHouseType(), HOUSE_TYPE_PLAYER) && house.getCreatorId() != null) {
            for (WelfareHousePrize prize : prizes) {
                if (prize.getDemonItemId() == null) {
                    continue;
                }
                DemonCabinetItem demonItem = iDemonCabinetItemService.getById(prize.getDemonItemId());
                if (demonItem == null || !Objects.equals(demonItem.getUserId(), house.getCreatorId())) {
                    continue;
                }
                if (Objects.equals(demonItem.getStatus(), DEMON_STATUS_CONSUMED)) {
                    demonItem.setStatus(DEMON_STATUS_AVAILABLE);
                    iDemonCabinetItemService.updateById(demonItem);
                }
            }
            log.info("赏屋{}无参与者，已将赏品退回创建者{}", house.getId(), house.getCreatorId());
        }
        house.setStatus(STATUS_ENDED);
        iWelfareHouseService.updateById(house);
    }

    private WelfareHouse requireHouse(Long id) {
        WelfareHouse house = iWelfareHouseService.getById(id);
        if (house == null) {
            throw new BizException(AppError.WELFARE_HOUSE_NOT_FOUND);
        }
        return house;
    }

    private LambdaQueryWrapper<WelfareHouse> buildPageWrapper(Long userId, String type) {
        LambdaQueryWrapper<WelfareHouse> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.equalsIgnoreCase(type, "official")) {
            wrapper.eq(WelfareHouse::getHouseType, HOUSE_TYPE_OFFICIAL)
                    .eq(WelfareHouse::getStatus, STATUS_RUNNING);
        } else if (StringUtils.equalsIgnoreCase(type, "player")) {
            wrapper.eq(WelfareHouse::getHouseType, HOUSE_TYPE_PLAYER)
                    .eq(WelfareHouse::getStatus, STATUS_RUNNING);
        } else if (StringUtils.equalsIgnoreCase(type, "ended")) {
            wrapper.eq(WelfareHouse::getStatus, STATUS_ENDED);
        } else if (StringUtils.equalsIgnoreCase(type, "joined")) {
            if (userId == null) {
                wrapper.eq(WelfareHouse::getId, -1L);
            } else {
                List<Long> houseIds = iWelfareHouseJoinService.list(new LambdaQueryWrapper<WelfareHouseJoin>()
                                .eq(WelfareHouseJoin::getUserId, userId))
                        .stream()
                        .map(WelfareHouseJoin::getHouseId)
                        .distinct()
                        .collect(Collectors.toList());
                if (CollectionUtils.isEmpty(houseIds)) {
                    wrapper.eq(WelfareHouse::getId, -1L);
                } else {
                    wrapper.in(WelfareHouse::getId, houseIds);
                }
            }
        } else {
            wrapper.eq(WelfareHouse::getStatus, STATUS_RUNNING);
        }
        wrapper.orderByDesc(WelfareHouse::getCreateTime);
        return wrapper;
    }

    private Set<Long> loadJoinedHouseIds(Long userId, List<WelfareHouse> houses) {
        if (userId == null || CollectionUtils.isEmpty(houses)) {
            return Collections.emptySet();
        }
        List<Long> houseIds = houses.stream().map(WelfareHouse::getId).collect(Collectors.toList());
        return iWelfareHouseJoinService.list(new LambdaQueryWrapper<WelfareHouseJoin>()
                        .eq(WelfareHouseJoin::getUserId, userId)
                        .in(WelfareHouseJoin::getHouseId, houseIds))
                .stream()
                .map(WelfareHouseJoin::getHouseId)
                .collect(Collectors.toSet());
    }

    private Map<Long, UserEntity> loadCreatorMap(List<WelfareHouse> houses) {
        if (CollectionUtils.isEmpty(houses)) {
            return Collections.emptyMap();
        }
        Set<Long> creatorIds = houses.stream()
                .map(WelfareHouse::getCreatorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (creatorIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return iUserService.listByIds(creatorIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, Function.identity(), (a, b) -> a));
    }

    private void fillCreatorInfo(WelfareHouseVo vo, UserEntity creator) {
        if (creator == null) {
            return;
        }
        vo.setCreatorName(creator.getUserName());
        vo.setCreatorPhone(creator.getPhone());
    }

    private WelfareHouseVo toVo(WelfareHouse house, boolean withPrizes, boolean joined, boolean adminView) {
        WelfareHouseVo vo = new WelfareHouseVo();
        BeanUtils.copyProperties(house, vo);
        vo.setHasPassword(Objects.equals(house.getRoomType(), ROOM_TYPE_PASSWORD)
                && StringUtils.isNotBlank(house.getRoomPassword()));
        vo.setJoined(joined);
        if (withPrizes) {
            List<WelfareHousePrize> prizes = iWelfareHousePrizeService.list(new LambdaQueryWrapper<WelfareHousePrize>()
                    .eq(WelfareHousePrize::getHouseId, house.getId()));
            Map<Long, UserEntity> winnerMap = loadWinnerMap(prizes);
            vo.setPrizes(prizes.stream().map(prize -> toPrizeVo(prize, winnerMap)).collect(Collectors.toList()));
        }
        if (adminView && house.getCreatorId() != null && vo.getCreatorName() == null) {
            UserEntity creator = iUserService.getById(house.getCreatorId());
            fillCreatorInfo(vo, creator);
        }
        return vo;
    }

    private Map<Long, UserEntity> loadWinnerMap(List<WelfareHousePrize> prizes) {
        Set<Long> winnerIds = prizes.stream()
                .map(WelfareHousePrize::getWinnerUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (winnerIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return iUserService.listByIds(winnerIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, Function.identity(), (a, b) -> a));
    }

    private WelfareHousePrizeVo toPrizeVo(WelfareHousePrize prize, Map<Long, UserEntity> winnerMap) {
        WelfareHousePrizeVo prizeVo = new WelfareHousePrizeVo();
        BeanUtils.copyProperties(prize, prizeVo);
        if (prize.getWinnerUserId() != null) {
            UserEntity winner = winnerMap.get(prize.getWinnerUserId());
            if (winner != null) {
                prizeVo.setWinnerUserName(winner.getUserName());
                prizeVo.setWinnerAvatar(winner.getAvatar());
            }
        }
        return prizeVo;
    }

    private List<WelfareHouseParticipantVo> loadParticipants(Long houseId) {
        List<WelfareHouseJoin> joins = iWelfareHouseJoinService.list(new LambdaQueryWrapper<WelfareHouseJoin>()
                .eq(WelfareHouseJoin::getHouseId, houseId)
                .orderByAsc(WelfareHouseJoin::getJoinTime));
        if (CollectionUtils.isEmpty(joins)) {
            return Collections.emptyList();
        }
        Set<Long> userIds = joins.stream()
                .map(WelfareHouseJoin::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, UserEntity> userMap = userIds.isEmpty()
                ? Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, Function.identity(), (a, b) -> a));
        List<WelfareHouseParticipantVo> participants = new ArrayList<>();
        for (WelfareHouseJoin join : joins) {
            WelfareHouseParticipantVo participantVo = new WelfareHouseParticipantVo();
            participantVo.setUserId(join.getUserId());
            UserEntity user = userMap.get(join.getUserId());
            if (user != null) {
                participantVo.setUserName(user.getUserName());
                participantVo.setAvatar(user.getAvatar());
            }
            participants.add(participantVo);
        }
        return participants;
    }
}
