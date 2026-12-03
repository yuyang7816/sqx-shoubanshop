package com.sqx.app.cabinet.bag.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.cabinet.bag.db.service.ICabinetItemService;
import com.sqx.app.cabinet.bag.domain.bo.CabinetListBo;
import com.sqx.app.cabinet.bag.domain.entity.CabinetItem;
import com.sqx.app.cabinet.bag.domain.vo.CabinetCountVo;
import com.sqx.app.cabinet.bag.enums.CabinetGoodsType;
import com.sqx.app.cabinet.bag.enums.CabinetItemSource;
import com.sqx.app.cabinet.bag.service.impl.CabinetBagServiceImpl;
import com.sqx.app.cabinet.demon.db.service.IDemonCabinetItemService;
import com.sqx.app.cabinet.demon.domain.entity.DemonCabinetItem;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CabinetServiceTest extends BaseUnitTest {

    @InjectMocks
    private CabinetBagServiceImpl cabinetBagService;

    @Mock
    private ICabinetItemService iCabinetItemService;
    @Mock
    private IDemonCabinetItemService iDemonCabinetItemService;

    @Test
    public void should_listInBagItems_when_statusZero() {
        CabinetItem item = new CabinetItem();
        item.setId(1L);
        item.setName("测试赏品");
        item.setSource(CabinetItemSource.PLUS.getCode());
        item.setStatus(0);
        when(iCabinetItemService.list(any(Wrapper.class))).thenReturn(Arrays.asList(item));

        assertEquals(1, cabinetBagService.list(1L, new CabinetListBo()).size());
        assertEquals("PLUS赏", cabinetBagService.list(1L, new CabinetListBo()).get(0).getSourceName());
    }

    @Test
    public void should_filterByGoodsType_when_spotTab() {
        CabinetItem spot = new CabinetItem();
        spot.setId(1L);
        spot.setGoodsType(CabinetGoodsType.SPOT.getCode());
        when(iCabinetItemService.list(any(Wrapper.class))).thenReturn(Arrays.asList(spot));

        CabinetListBo bo = new CabinetListBo();
        bo.setGoodsType(CabinetGoodsType.SPOT.getCode());
        assertEquals(1, cabinetBagService.list(1L, bo).size());
    }

    @Test
    public void should_countSpotAndPresaleSeparately() {
        when(iCabinetItemService.count(any())).thenReturn(5L, 3L, 2L);

        CabinetCountVo countVo = cabinetBagService.count(1L);
        assertEquals(Long.valueOf(5L), countVo.getCount());
        assertEquals(Long.valueOf(3L), countVo.getSpotCount());
        assertEquals(Long.valueOf(2L), countVo.getPresaleCount());
    }

    @Test
    public void should_returnEmptyList_when_noItems() {
        when(iCabinetItemService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());
        assertTrue(cabinetBagService.list(1L, new CabinetListBo()).isEmpty());
    }

    @Test
    public void should_showFanSourceName_when_fanSource() {
        CabinetItem item = new CabinetItem();
        item.setId(2L);
        item.setSource(CabinetItemSource.FAN.getCode());
        when(iCabinetItemService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(item));

        assertEquals("一番赏", cabinetBagService.list(1L, new CabinetListBo()).get(0).getSourceName());
    }

    @Test
    public void should_moveToDemon_when_validItems() {
        CabinetItem item = new CabinetItem();
        item.setId(10L);
        item.setUserId(1L);
        item.setName("待入魔王柜");
        item.setImageUrl("/img/x.png");
        item.setGoodsType(1);
        item.setStatus(0);
        when(iCabinetItemService.listByIds(any())).thenReturn(Collections.singletonList(item));
        when(iCabinetItemService.updateById(any(CabinetItem.class))).thenReturn(true);

        int moved = cabinetBagService.moveToDemon(1L, Collections.singletonList(10L));

        assertEquals(1, moved);
        verify(iDemonCabinetItemService).save(any(DemonCabinetItem.class));
        verify(iCabinetItemService).updateById(item);
        assertEquals(Integer.valueOf(2), item.getStatus());
    }

    @Test(expected = BizException.class)
    public void should_rejectMove_when_itemNotFound() {
        when(iCabinetItemService.listByIds(any())).thenReturn(Collections.emptyList());

        try {
            cabinetBagService.moveToDemon(1L, Collections.singletonList(99L));
        } catch (BizException e) {
            assertEquals(AppError.CABINET_ITEM_NOT_FOUND, e.getErrorCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectMove_when_wrongUser() {
        CabinetItem item = new CabinetItem();
        item.setId(10L);
        item.setUserId(2L);
        item.setStatus(0);
        when(iCabinetItemService.listByIds(any())).thenReturn(Collections.singletonList(item));

        try {
            cabinetBagService.moveToDemon(1L, Collections.singletonList(10L));
        } catch (BizException e) {
            assertEquals(AppError.CABINET_ITEM_NOT_FOUND, e.getErrorCode());
            throw e;
        }
    }
}
