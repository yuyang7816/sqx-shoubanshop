package com.sqx.app.cabinet.demon.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.cabinet.bag.db.service.ICabinetItemService;
import com.sqx.app.cabinet.demon.db.service.IDemonCabinetItemService;
import com.sqx.app.cabinet.demon.domain.entity.DemonCabinetItem;
import com.sqx.app.cabinet.demon.domain.vo.DemonCabinetItemVo;
import com.sqx.app.cabinet.demon.service.impl.DemonCabinetServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class DemonCabinetServiceTest extends BaseUnitTest {

    @InjectMocks
    private DemonCabinetServiceImpl demonCabinetService;

    @Mock
    private IDemonCabinetItemService iDemonCabinetItemService;
    @Mock
    private ICabinetItemService iCabinetItemService;

    @BeforeClass
    public static void initEntity() {
        initTableInfo(DemonCabinetItem.class);
    }

    @Test
    public void should_listAvailableItems_when_userHasItems() {
        DemonCabinetItem item = new DemonCabinetItem();
        item.setId(1L);
        item.setUserId(10L);
        item.setName("测试赏品");
        item.setStatus(0);
        when(iDemonCabinetItemService.list(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.singletonList(item));

        List<DemonCabinetItemVo> list = demonCabinetService.list(10L);

        assertEquals(1, list.size());
        assertEquals("测试赏品", list.get(0).getName());
    }

    @Test
    public void should_returnZeroCount_when_noAvailableItems() {
        when(iDemonCabinetItemService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);
        assertEquals(0L, demonCabinetService.count(10L));
    }

    @Test
    public void should_countAvailableItems_when_userHasItems() {
        when(iDemonCabinetItemService.count(any(LambdaQueryWrapper.class))).thenReturn(3L);
        assertEquals(3L, demonCabinetService.count(10L));
    }

    @Test
    public void should_restoreToCabinet_when_demonItemAvailable() {
        DemonCabinetItem item = new DemonCabinetItem();
        item.setId(1L);
        item.setUserId(10L);
        item.setName("测试赏品");
        item.setImageUrl("img");
        item.setGoodsType(1);
        item.setStatus(0);
        when(iDemonCabinetItemService.listByIds(Collections.singletonList(1L))).thenReturn(Arrays.asList(item));

        int restored = demonCabinetService.restore(10L, Collections.singletonList(1L));

        assertEquals(1, restored);
        verify(iDemonCabinetItemService).updateById(any(DemonCabinetItem.class));
        verify(iCabinetItemService).save(any());
    }

    @Test
    public void should_restoreMultipleItems_when_allValid() {
        DemonCabinetItem item1 = buildItem(1L, 10L, 0);
        DemonCabinetItem item2 = buildItem(2L, 10L, 0);
        when(iDemonCabinetItemService.listByIds(Arrays.asList(1L, 2L))).thenReturn(Arrays.asList(item1, item2));

        int restored = demonCabinetService.restore(10L, Arrays.asList(1L, 2L));

        assertEquals(2, restored);
        verify(iCabinetItemService, times(2)).save(any());
    }

    @Test
    public void should_deduplicateItemIds_onRestore() {
        DemonCabinetItem item = buildItem(1L, 10L, 0);
        when(iDemonCabinetItemService.listByIds(Collections.singletonList(1L))).thenReturn(Collections.singletonList(item));

        int restored = demonCabinetService.restore(10L, Arrays.asList(1L, 1L));

        assertEquals(1, restored);
        verify(iCabinetItemService, times(1)).save(any());
    }

    @Test(expected = BizException.class)
    public void should_rejectRestore_when_itemNotFound() {
        when(iDemonCabinetItemService.listByIds(Collections.singletonList(99L))).thenReturn(Collections.emptyList());
        try {
            demonCabinetService.restore(10L, Collections.singletonList(99L));
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_DEMON_ITEM_NOT_FOUND.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectRestore_when_notOwner() {
        DemonCabinetItem item = new DemonCabinetItem();
        item.setId(1L);
        item.setUserId(99L);
        item.setStatus(0);
        when(iDemonCabinetItemService.listByIds(Collections.singletonList(1L))).thenReturn(Arrays.asList(item));

        try {
            demonCabinetService.restore(10L, Collections.singletonList(1L));
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_DEMON_ITEM_NOT_OWNER.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectRestore_when_statusConsumed() {
        DemonCabinetItem item = buildItem(1L, 10L, 1);
        when(iDemonCabinetItemService.listByIds(Collections.singletonList(1L))).thenReturn(Collections.singletonList(item));
        try {
            demonCabinetService.restore(10L, Collections.singletonList(1L));
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_DEMON_ITEM_STATUS_ERROR.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    private DemonCabinetItem buildItem(Long id, Long userId, int status) {
        DemonCabinetItem item = new DemonCabinetItem();
        item.setId(id);
        item.setUserId(userId);
        item.setName("赏品" + id);
        item.setImageUrl("img");
        item.setGoodsType(1);
        item.setStatus(status);
        return item;
    }
}
