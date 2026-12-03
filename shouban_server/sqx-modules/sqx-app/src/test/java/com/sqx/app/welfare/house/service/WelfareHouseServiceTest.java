package com.sqx.app.welfare.house.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.cabinet.bag.db.service.ICabinetItemService;
import com.sqx.app.cabinet.demon.db.service.IDemonCabinetItemService;
import com.sqx.app.prize.record.db.service.IWinRecordService;
import com.sqx.app.welfare.house.db.service.IWelfareHouseJoinService;
import com.sqx.app.welfare.house.db.service.IWelfareHousePrizeService;
import com.sqx.app.welfare.house.db.service.IWelfareHouseService;
import com.sqx.app.cabinet.demon.domain.entity.DemonCabinetItem;
import com.sqx.app.welfare.house.domain.bo.*;
import com.sqx.app.welfare.house.domain.entity.WelfareHouse;
import com.sqx.app.welfare.house.domain.entity.WelfareHouseJoin;
import com.sqx.app.welfare.house.domain.entity.WelfareHousePrize;
import com.sqx.app.welfare.house.domain.vo.WelfareHouseVo;
import com.sqx.app.welfare.house.service.impl.WelfareHouseServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class WelfareHouseServiceTest extends BaseUnitTest {

    @InjectMocks
    private WelfareHouseServiceImpl welfareHouseService;

    @Mock
    private IWelfareHouseService iWelfareHouseService;
    @Mock
    private IWelfareHousePrizeService iWelfareHousePrizeService;
    @Mock
    private IWelfareHouseJoinService iWelfareHouseJoinService;
    @Mock
    private IDemonCabinetItemService iDemonCabinetItemService;
    @Mock
    private ICabinetItemService iCabinetItemService;
    @Mock
    private IWinRecordService iWinRecordService;
    @Mock
    private IUserService iUserService;

    @BeforeClass
    public static void initEntity() {
        initTableInfo(WelfareHouse.class, WelfareHouseJoin.class, WelfareHousePrize.class, DemonCabinetItem.class);
    }

    @Before
    public void initSelf() {
        ReflectionTestUtils.setField(welfareHouseService, "self", welfareHouseService);
        when(iWelfareHouseService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
    }

    @Test
    public void should_pageRunningHouses_when_typeDefault() {
        WelfareHouse house = buildRunningHouse(1L, 1);
        Page<WelfareHouse> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(house));
        page.setTotal(1);
        when(iWelfareHouseService.page(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);
        when(iWelfareHouseJoinService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        WelfareHousePageBo bo = new WelfareHousePageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        IPage<WelfareHouseVo> result = welfareHouseService.page(100L, bo);

        assertEquals(1, result.getRecords().size());
        assertEquals("测试赏屋", result.getRecords().get(0).getName());
    }

    @Test
    public void should_info_when_userJoined() {
        WelfareHouse house = buildRunningHouse(10L, 2);
        house.setCreatorId(200L);
        when(iWelfareHouseService.getById(10L)).thenReturn(house);
        when(iWelfareHouseJoinService.count(any(LambdaQueryWrapper.class))).thenReturn(1L);
        when(iWelfareHouseJoinService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(iWelfareHousePrizeService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(new WelfareHousePrize()));

        WelfareHouseInfoBo bo = new WelfareHouseInfoBo();
        bo.setId(10L);
        WelfareHouseVo vo = welfareHouseService.info(100L, bo);

        assertTrue(vo.getJoined());
    }

    @Test
    public void should_createHouse_when_demonItemsValid() {
        DemonCabinetItem demonItem = new DemonCabinetItem();
        demonItem.setId(1L);
        demonItem.setUserId(10L);
        demonItem.setName("魔王柜赏品");
        demonItem.setImageUrl("img");
        demonItem.setStatus(0);
        when(iDemonCabinetItemService.listByIds(Collections.singletonList(1L))).thenReturn(Collections.singletonList(demonItem));
        doAnswer(invocation -> {
            WelfareHouse house = invocation.getArgument(0);
            house.setId(100L);
            return true;
        }).when(iWelfareHouseService).save(any(WelfareHouse.class));
        when(iWelfareHousePrizeService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        WelfareHouseCreateBo bo = new WelfareHouseCreateBo();
        bo.setName("测试赏屋");
        bo.setIntro("简介");
        bo.setOpenType(2);
        bo.setDemonItemIds(Collections.singletonList(1L));

        assertNotNull(welfareHouseService.create(10L, bo));
        verify(iDemonCabinetItemService).updateById(any(DemonCabinetItem.class));
        verify(iWelfareHouseJoinService, never()).save(any());
    }

    @Test(expected = BizException.class)
    public void should_rejectCreate_when_demonItemNotFound() {
        when(iDemonCabinetItemService.listByIds(Collections.singletonList(99L))).thenReturn(Collections.emptyList());
        WelfareHouseCreateBo bo = new WelfareHouseCreateBo();
        bo.setName("测试赏屋");
        bo.setDemonItemIds(Collections.singletonList(99L));
        try {
            welfareHouseService.create(10L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_DEMON_ITEM_NOT_FOUND.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectCreate_when_timedDrawWithoutTime() {
        DemonCabinetItem demonItem = new DemonCabinetItem();
        demonItem.setId(1L);
        demonItem.setUserId(10L);
        demonItem.setStatus(0);
        when(iDemonCabinetItemService.listByIds(Collections.singletonList(1L))).thenReturn(Collections.singletonList(demonItem));

        WelfareHouseCreateBo bo = new WelfareHouseCreateBo();
        bo.setName("测试赏屋");
        bo.setOpenType(1);
        bo.setDemonItemIds(Collections.singletonList(1L));
        try {
            welfareHouseService.create(10L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_HOUSE_DRAW_TIME_REQUIRED.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test
    public void should_autoRefund_when_drawTimePassedAndNoParticipant() {
        WelfareHouse house = buildRunningHouse(38L, 2);
        house.setCreatorId(200L);
        house.setOpenType(1);
        house.setDrawTime(LocalDateTime.now().minusMinutes(1));

        WelfareHousePrize prize = new WelfareHousePrize();
        prize.setId(1L);
        prize.setHouseId(38L);
        prize.setDemonItemId(5L);

        DemonCabinetItem demonItem = new DemonCabinetItem();
        demonItem.setId(5L);
        demonItem.setUserId(200L);
        demonItem.setStatus(1);

        when(iWelfareHouseService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(house));
        when(iWelfareHouseJoinService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(iWelfareHousePrizeService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(prize));
        when(iDemonCabinetItemService.getById(5L)).thenReturn(demonItem);

        welfareHouseService.drawDueTimedHouses();

        verify(iDemonCabinetItemService).updateById(any(DemonCabinetItem.class));
        verify(iCabinetItemService, never()).save(any());
        verify(iWelfareHouseService).updateById(any(WelfareHouse.class));
        assertEquals(Integer.valueOf(2), house.getStatus());
    }

    @Test
    public void should_autoDrawDueHouse_when_drawTimePassed() {
        WelfareHouse house = buildRunningHouse(38L, 2);
        house.setOpenType(1);
        house.setDrawTime(LocalDateTime.now().minusMinutes(1));

        WelfareHouseJoin join = new WelfareHouseJoin();
        join.setId(1L);
        join.setHouseId(38L);
        join.setUserId(100L);

        WelfareHousePrize prize = new WelfareHousePrize();
        prize.setId(1L);
        prize.setHouseId(38L);
        prize.setPrizeName("测试赏品");
        prize.setPrizeImage("img");

        when(iWelfareHouseService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(house));
        when(iWelfareHouseJoinService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(join));
        when(iWelfareHousePrizeService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(prize));

        welfareHouseService.drawDueTimedHouses();

        verify(iCabinetItemService).save(any());
        verify(iWinRecordService).save(any());
        verify(iWelfareHouseService).updateById(any(WelfareHouse.class));
        assertEquals(Integer.valueOf(2), house.getStatus());
    }

    @Test
    public void should_join_when_houseRunning() {
        WelfareHouse house = buildRunningHouse(10L, 2);
        when(iWelfareHouseService.getById(10L)).thenReturn(house);
        when(iWelfareHouseJoinService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);

        WelfareHouseJoinBo bo = new WelfareHouseJoinBo();
        bo.setHouseId(10L);
        welfareHouseService.join(100L, bo);

        verify(iWelfareHouseJoinService).save(any(WelfareHouseJoin.class));
        verify(iWelfareHouseService).updateById(any(WelfareHouse.class));
    }

    @Test(expected = BizException.class)
    public void should_rejectJoin_when_creatorJoinOwnHouse() {
        WelfareHouse house = buildRunningHouse(10L, 2);
        house.setCreatorId(100L);
        when(iWelfareHouseService.getById(10L)).thenReturn(house);

        WelfareHouseJoinBo bo = new WelfareHouseJoinBo();
        bo.setHouseId(10L);
        try {
            welfareHouseService.join(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_HOUSE_CREATOR_CANNOT_JOIN.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectJoin_when_alreadyJoined() {
        WelfareHouse house = buildRunningHouse(10L, 2);
        when(iWelfareHouseService.getById(10L)).thenReturn(house);
        when(iWelfareHouseJoinService.count(any(LambdaQueryWrapper.class))).thenReturn(1L);

        WelfareHouseJoinBo bo = new WelfareHouseJoinBo();
        bo.setHouseId(10L);
        try {
            welfareHouseService.join(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_HOUSE_ALREADY_JOINED.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectJoin_when_notRunning() {
        WelfareHouse house = buildRunningHouse(10L, 2);
        house.setStatus(2);
        when(iWelfareHouseService.getById(10L)).thenReturn(house);

        WelfareHouseJoinBo bo = new WelfareHouseJoinBo();
        bo.setHouseId(10L);
        try {
            welfareHouseService.join(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_HOUSE_NOT_RUNNING.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test
    public void should_drawByCreator_when_playerHouse() {
        WelfareHouse house = buildRunningHouse(10L, 2);
        house.setCreatorId(100L);
        when(iWelfareHouseService.getById(10L)).thenAnswer(invocation -> {
            WelfareHouse h = buildRunningHouse(10L, 2);
            h.setCreatorId(100L);
            if (house.getStatus() == 2) {
                h.setStatus(2);
            }
            return h;
        });

        WelfareHouseJoin join = new WelfareHouseJoin();
        join.setId(1L);
        join.setHouseId(10L);
        join.setUserId(100L);
        when(iWelfareHouseJoinService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(join));

        WelfareHousePrize prize = new WelfareHousePrize();
        prize.setId(1L);
        prize.setHouseId(10L);
        prize.setPrizeName("测试赏品");
        prize.setPrizeImage("img");
        when(iWelfareHousePrizeService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(prize));

        WelfareHouseDrawBo bo = new WelfareHouseDrawBo();
        bo.setHouseId(10L);
        WelfareHouseVo vo = welfareHouseService.drawByCreator(100L, bo);

        assertNotNull(vo);
        verify(iCabinetItemService).save(any());
        verify(iWinRecordService).save(any());
    }

    @Test(expected = BizException.class)
    public void should_rejectDrawByCreator_when_notCreator() {
        WelfareHouse house = buildRunningHouse(10L, 2);
        house.setCreatorId(200L);
        when(iWelfareHouseService.getById(10L)).thenReturn(house);

        WelfareHouseDrawBo bo = new WelfareHouseDrawBo();
        bo.setHouseId(10L);
        try {
            welfareHouseService.drawByCreator(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_HOUSE_NOT_CREATOR.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test
    public void should_adminSaveOfficialHouse_when_prizesConfigured() {
        doAnswer(invocation -> {
            WelfareHouse house = invocation.getArgument(0);
            house.setId(200L);
            return true;
        }).when(iWelfareHouseService).save(any(WelfareHouse.class));
        when(iWelfareHouseService.getById(200L)).thenAnswer(invocation -> {
            WelfareHouse house = new WelfareHouse();
            house.setId(200L);
            house.setName("官方赏屋");
            house.setHouseType(1);
            house.setStatus(1);
            house.setPrizeCount(1);
            return house;
        });
        when(iWelfareHousePrizeService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(new WelfareHousePrize()));

        WelfareHouseAdminSaveBo bo = new WelfareHouseAdminSaveBo();
        bo.setName("官方赏屋");
        bo.setIntro("测试");
        WelfareHousePrizeItemBo prize = new WelfareHousePrizeItemBo();
        prize.setPrizeName("限定手办");
        bo.setPrizes(Collections.singletonList(prize));

        WelfareHouseVo vo = welfareHouseService.adminSave(bo);
        assertNotNull(vo);
        verify(iWelfareHousePrizeService).saveBatch(anyList());
    }

    @Test(expected = BizException.class)
    public void should_rejectAdminSave_when_noPrizes() {
        WelfareHouseAdminSaveBo bo = new WelfareHouseAdminSaveBo();
        bo.setName("空赏屋");
        bo.setPrizes(Collections.emptyList());
        try {
            welfareHouseService.adminSave(bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_HOUSE_NO_PRIZE.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test
    public void should_adminDraw_when_houseRunning() {
        WelfareHouse house = buildRunningHouse(10L, 1);
        when(iWelfareHouseService.getById(10L)).thenReturn(house);

        WelfareHouseJoin join = new WelfareHouseJoin();
        join.setId(1L);
        join.setHouseId(10L);
        join.setUserId(100L);
        when(iWelfareHouseJoinService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(join));

        WelfareHousePrize prize = new WelfareHousePrize();
        prize.setId(1L);
        prize.setHouseId(10L);
        prize.setPrizeName("测试赏品");
        prize.setPrizeImage("img");
        when(iWelfareHousePrizeService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(prize));

        WelfareHouseAdminDrawBo bo = new WelfareHouseAdminDrawBo();
        bo.setId(10L);
        welfareHouseService.adminDraw(bo);

        verify(iCabinetItemService).save(any());
        verify(iWinRecordService).save(any());
        verify(iWelfareHouseService).updateById(any(WelfareHouse.class));
        assertEquals(Integer.valueOf(2), house.getStatus());
    }

    @Test
    public void should_refundAndClose_when_drawWithNoParticipant() {
        WelfareHouse house = buildRunningHouse(10L, 2);
        house.setCreatorId(200L);
        when(iWelfareHouseService.getById(10L)).thenReturn(house);
        when(iWelfareHouseJoinService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        WelfareHousePrize prize = new WelfareHousePrize();
        prize.setId(1L);
        prize.setHouseId(10L);
        prize.setDemonItemId(5L);
        when(iWelfareHousePrizeService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(prize));

        DemonCabinetItem demonItem = new DemonCabinetItem();
        demonItem.setId(5L);
        demonItem.setUserId(200L);
        demonItem.setStatus(1);
        when(iDemonCabinetItemService.getById(5L)).thenReturn(demonItem);

        WelfareHouseAdminDrawBo bo = new WelfareHouseAdminDrawBo();
        bo.setId(10L);
        welfareHouseService.adminDraw(bo);

        verify(iDemonCabinetItemService).updateById(any(DemonCabinetItem.class));
        verify(iCabinetItemService, never()).save(any());
        verify(iWelfareHouseService).updateById(any(WelfareHouse.class));
        assertEquals(Integer.valueOf(2), house.getStatus());
    }

    @Test
    public void should_adminDelete_when_draft() {
        WelfareHouse house = buildRunningHouse(10L, 1);
        house.setStatus(0);
        when(iWelfareHouseService.getById(10L)).thenReturn(house);

        WelfareHouseInfoBo bo = new WelfareHouseInfoBo();
        bo.setId(10L);
        welfareHouseService.adminDelete(bo);

        verify(iWelfareHousePrizeService).remove(any(LambdaQueryWrapper.class));
        verify(iWelfareHouseJoinService).remove(any(LambdaQueryWrapper.class));
        verify(iWelfareHouseService).removeById(10L);
    }

    @Test(expected = BizException.class)
    public void should_rejectAdminUpdate_when_ended() {
        WelfareHouse house = buildRunningHouse(10L, 1);
        house.setStatus(2);
        when(iWelfareHouseService.getById(10L)).thenReturn(house);

        WelfareHouseAdminUpdateBo bo = new WelfareHouseAdminUpdateBo();
        bo.setId(10L);
        bo.setName("新名称");
        try {
            welfareHouseService.adminUpdate(bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_HOUSE_ALREADY_ENDED.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    private WelfareHouse buildRunningHouse(Long id, int houseType) {
        WelfareHouse house = new WelfareHouse();
        house.setId(id);
        house.setName("测试赏屋");
        house.setHouseType(houseType);
        house.setStatus(1);
        house.setJoinCount(1);
        house.setPrizeCount(1);
        return house;
    }
}
