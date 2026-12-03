package com.sqx.app.prize.draw.service;

import com.sqx.app.cabinet.bag.db.service.ICabinetItemService;
import com.sqx.app.cabinet.bag.domain.entity.CabinetItem;
import com.sqx.app.cabinet.demon.db.service.IDemonCabinetItemService;
import com.sqx.app.cabinet.demon.domain.entity.DemonCabinetItem;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;
import com.sqx.app.prize.draw.domain.entity.DrawResult;
import com.sqx.app.prize.draw.enums.DrawResultChoice;
import com.sqx.app.prize.draw.enums.DrawType;
import com.sqx.app.prize.draw.service.impl.DrawExecutionServiceImpl;
import com.sqx.app.prize.record.db.service.IWinRecordService;
import com.sqx.app.prize.record.domain.entity.WinRecord;
import com.sqx.app.support.BaseUnitTest;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class DuplicatePrizeServiceTest extends BaseUnitTest {

    @InjectMocks
    private DrawExecutionServiceImpl drawExecutionService;

    @Mock
    private ICabinetItemService iCabinetItemService;
    @Mock
    private IDemonCabinetItemService iDemonCabinetItemService;
    @Mock
    private IWinRecordService iWinRecordService;
    @Mock
    private com.sqx.app.prize.draw.db.service.IDrawResultService iDrawResultService;

    @Before
    public void setUp() {
        when(iCabinetItemService.count(any())).thenReturn(1L);
    }

    @Test
    public void should_detectDuplicate_when_cabinetHasSameName() {
        assertTrue(drawExecutionService.isDuplicatePrize(1L, "基础款 幻想猫猫"));
    }

    @Test
    public void should_notDuplicate_when_cabinetEmpty() {
        when(iCabinetItemService.count(any())).thenReturn(0L);
        when(iDemonCabinetItemService.count(any())).thenReturn(0L);
        assertFalse(drawExecutionService.isDuplicatePrize(1L, "基础款 幻想猫猫"));
    }

    @Test
    public void should_detectDuplicate_when_demonHasSameName() {
        when(iCabinetItemService.count(any())).thenReturn(0L);
        when(iDemonCabinetItemService.count(any())).thenReturn(1L);
        assertTrue(drawExecutionService.isDuplicatePrize(1L, "隐藏款 机甲觉醒"));
    }

    @Test
    public void should_notDuplicate_when_onlyDifferentNameInBag() {
        when(iCabinetItemService.count(any())).thenReturn(0L);
        when(iDemonCabinetItemService.count(any())).thenReturn(0L);
        assertFalse(drawExecutionService.isDuplicatePrize(1L, "全新赏品"));
    }

    @Test
    public void should_grantToDemon_when_skipDuplicate() {
        DrawResult result = new DrawResult();
        result.setId(10L);
        result.setPrizeName("隐藏款");
        result.setGoodsType(1);

        drawExecutionService.grantToDemonCabinet(1L, result);

        verify(iDemonCabinetItemService).save(any(DemonCabinetItem.class));
    }

    @Test
    public void should_grantToCabinet_when_plusDrawNotDuplicate() {
        DrawOrder order = new DrawOrder();
        order.setId(100L);
        order.setUserId(1L);
        order.setDrawType(DrawType.PLUS.getCode());

        DrawResult result = new DrawResult();
        result.setId(20L);
        result.setPrizeName("欧皇款");
        result.setPrizeImage("/img/a.png");
        result.setGoodsType(1);

        when(iCabinetItemService.save(any(CabinetItem.class))).thenAnswer(invocation -> {
            CabinetItem item = invocation.getArgument(0);
            item.setId(501L);
            return true;
        });

        drawExecutionService.grantToCabinet(order, result);

        ArgumentCaptor<CabinetItem> captor = ArgumentCaptor.forClass(CabinetItem.class);
        verify(iCabinetItemService).save(captor.capture());
        assertEquals("欧皇款", captor.getValue().getName());
        assertEquals(Integer.valueOf(2), captor.getValue().getSource());
        verify(iDrawResultService).updateById(result);
        assertEquals(Long.valueOf(501L), result.getCabinetItemId());
        assertEquals(Integer.valueOf(DrawResultChoice.BUY.getCode()), result.getUserChoice());
    }

    @Test
    public void should_saveWinRecord_when_grantToCabinet() {
        DrawOrder order = new DrawOrder();
        order.setId(100L);
        order.setUserId(1L);
        order.setDrawType(DrawType.FAN.getCode());

        DrawResult result = new DrawResult();
        result.setId(21L);
        result.setPrizeName("A赏");
        result.setPrizeImage("/img/fan.png");
        result.setGoodsType(1);

        when(iCabinetItemService.save(any(CabinetItem.class))).thenAnswer(invocation -> {
            CabinetItem item = invocation.getArgument(0);
            item.setId(502L);
            return true;
        });

        drawExecutionService.grantToCabinet(order, result);

        ArgumentCaptor<WinRecord> recordCaptor = ArgumentCaptor.forClass(WinRecord.class);
        verify(iWinRecordService).save(recordCaptor.capture());
        assertEquals("A赏", recordCaptor.getValue().getPrizeName());
        assertEquals(Integer.valueOf(2), recordCaptor.getValue().getSource());
    }

    @Test
    public void should_savePlusWinRecord_when_saveWinRecordDirectly() {
        drawExecutionService.saveWinRecord(1L, 2, "基础款", "/img/base.png");

        ArgumentCaptor<WinRecord> captor = ArgumentCaptor.forClass(WinRecord.class);
        verify(iWinRecordService).save(captor.capture());
        assertEquals(Integer.valueOf(1), captor.getValue().getSource());
        assertEquals("基础款", captor.getValue().getPrizeName());
    }
}
