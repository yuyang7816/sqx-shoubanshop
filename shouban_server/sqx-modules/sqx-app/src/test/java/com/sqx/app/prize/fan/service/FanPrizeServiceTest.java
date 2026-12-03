package com.sqx.app.prize.fan.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.prize.fan.db.service.IPrizeFanBoxService;
import com.sqx.app.prize.fan.db.service.IPrizeFanItemService;
import com.sqx.app.prize.fan.db.service.IPrizeFanPackService;
import com.sqx.app.prize.fan.domain.bo.*;
import com.sqx.app.prize.fan.domain.entity.PrizeFanBox;
import com.sqx.app.prize.fan.domain.entity.PrizeFanItem;
import com.sqx.app.prize.fan.domain.entity.PrizeFanPack;
import com.sqx.app.prize.fan.domain.vo.PrizeFanBoxVo;
import com.sqx.app.prize.fan.domain.vo.PrizeFanItemVo;
import com.sqx.app.prize.fan.domain.vo.PrizeFanPackVo;
import com.sqx.app.prize.fan.service.impl.FanPrizeServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class FanPrizeServiceTest extends BaseUnitTest {

    @InjectMocks
    private FanPrizeServiceImpl fanPrizeService;

    @Mock
    private IPrizeFanPackService iPrizeFanPackService;

    @Mock
    private IPrizeFanBoxService iPrizeFanBoxService;

    @Mock
    private IPrizeFanItemService iPrizeFanItemService;

    @Test
    public void should_return_onShelf_pack_for_app_info() {
        when(iPrizeFanPackService.getById(1L)).thenReturn(buildPack(1L, 1));

        PrizeFanInfoBo bo = new PrizeFanInfoBo();
        bo.setId(1L);
        PrizeFanPackVo vo = fanPrizeService.info(bo);

        assertNotNull(vo);
        assertEquals("测试一番赏套系", vo.getName());
    }

    @Test(expected = BizException.class)
    public void should_throw_when_app_info_off_shelf() {
        when(iPrizeFanPackService.getById(1L)).thenReturn(buildPack(1L, 0));

        PrizeFanInfoBo bo = new PrizeFanInfoBo();
        bo.setId(1L);
        fanPrizeService.info(bo);
    }

    @Test
    public void should_page_on_shelf_only_for_app() {
        Page<PrizeFanPack> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(buildPack(1L, 1)));
        page.setTotal(1);
        when(iPrizeFanPackService.page(any(), any())).thenReturn(page);

        PrizeFanPageBo bo = new PrizeFanPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        IPage<PrizeFanPackVo> result = fanPrizeService.page(bo);

        assertEquals(1, result.getRecords().size());
        verify(iPrizeFanPackService).page(any(), any());
    }

    @Test
    public void should_return_box_with_remain_qty() {
        PrizeFanBox box = buildBox(10L, 1L, 1, 0);
        when(iPrizeFanBoxService.getById(10L)).thenReturn(box);
        when(iPrizeFanItemService.list(any(Wrapper.class))).thenReturn(Arrays.asList(
                buildItem(1L, 10L, "A赏", 2, 2),
                buildItem(2L, 10L, "B赏", 3, 1)
        ));
        when(iPrizeFanPackService.getById(1L)).thenReturn(buildPack(1L, 1));

        PrizeFanBoxInfoBo bo = new PrizeFanBoxInfoBo();
        bo.setBoxId(10L);
        PrizeFanBoxVo vo = fanPrizeService.boxInfo(bo, null);

        assertEquals(Integer.valueOf(3), vo.getRemainTotal());
        assertEquals(2, vo.getItems().size());
        assertEquals(Integer.valueOf(2), vo.getItems().get(0).getRemainQty());
    }

    @Test
    public void should_list_boxes_with_sold_out_status() {
        when(iPrizeFanPackService.getById(1L)).thenReturn(buildPack(1L, 1));
        when(iPrizeFanBoxService.list(any(Wrapper.class))).thenReturn(Arrays.asList(
                buildBox(10L, 1L, 1, 0),
                buildBox(11L, 1L, 2, 1)
        ));
        when(iPrizeFanItemService.list(any(Wrapper.class)))
                .thenReturn(Collections.singletonList(buildItem(1L, 10L, "A赏", 1, 1)))
                .thenReturn(Collections.singletonList(buildItem(2L, 11L, "A赏", 1, 0)));

        PrizeFanBoxListBo bo = new PrizeFanBoxListBo();
        bo.setPackId(1L);
        List<PrizeFanBoxVo> boxes = fanPrizeService.boxList(bo);

        assertEquals(2, boxes.size());
        assertEquals(Integer.valueOf(1), boxes.get(0).getRemainTotal());
        assertEquals(Integer.valueOf(0), boxes.get(1).getRemainTotal());
        assertEquals(Integer.valueOf(1), boxes.get(1).getStatus());
    }

    @Test(expected = BizException.class)
    public void should_throw_when_box_sold_out_for_draw() {
        when(iPrizeFanBoxService.getById(10L)).thenReturn(buildBox(10L, 1L, 1, 1));
        fanPrizeService.getAvailableBox(10L);
    }

    @Test
    public void should_update_pack_shelf_status() {
        when(iPrizeFanPackService.getById(1L)).thenReturn(buildPack(1L, 1));
        when(iPrizeFanPackService.updateById(any(PrizeFanPack.class))).thenReturn(true);

        PrizeFanPackShelfBo bo = new PrizeFanPackShelfBo();
        bo.setId(1L);
        bo.setStatus(0);
        fanPrizeService.updatePackShelf(bo);

        ArgumentCaptor<PrizeFanPack> captor = ArgumentCaptor.forClass(PrizeFanPack.class);
        verify(iPrizeFanPackService).updateById(captor.capture());
        assertEquals(Integer.valueOf(0), captor.getValue().getStatus());
    }

    @Test
    public void should_save_item_with_default_remain_qty() {
        when(iPrizeFanBoxService.getById(10L)).thenReturn(buildBox(10L, 1L, 1, 0));
        when(iPrizeFanItemService.save(any(PrizeFanItem.class))).thenReturn(true);
        when(iPrizeFanItemService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());
        when(iPrizeFanBoxService.updateById(any(PrizeFanBox.class))).thenReturn(true);

        PrizeFanItemSaveBo bo = new PrizeFanItemSaveBo();
        bo.setBoxId(10L);
        bo.setName("A赏 手办");
        bo.setGrade("A");
        bo.setTotalQty(5);
        fanPrizeService.saveItem(bo);

        ArgumentCaptor<PrizeFanItem> captor = ArgumentCaptor.forClass(PrizeFanItem.class);
        verify(iPrizeFanItemService).save(captor.capture());
        assertEquals(Integer.valueOf(5), captor.getValue().getRemainQty());
    }

    @Test(expected = BizException.class)
    public void should_throw_when_remain_qty_exceed_total() {
        when(iPrizeFanBoxService.getById(10L)).thenReturn(buildBox(10L, 1L, 1, 0));

        PrizeFanItemSaveBo bo = new PrizeFanItemSaveBo();
        bo.setBoxId(10L);
        bo.setName("A赏 手办");
        bo.setTotalQty(2);
        bo.setRemainQty(5);
        fanPrizeService.saveItem(bo);
    }

    private PrizeFanPack buildPack(Long id, int status) {
        PrizeFanPack pack = new PrizeFanPack();
        pack.setId(id);
        pack.setName("测试一番赏套系");
        pack.setPriceSingle(new BigDecimal("29.90"));
        pack.setBoxCount(2);
        pack.setStatus(status);
        return pack;
    }

    private PrizeFanBox buildBox(Long id, Long packId, int boxNo, int status) {
        PrizeFanBox box = new PrizeFanBox();
        box.setId(id);
        box.setPackId(packId);
        box.setBoxNo(boxNo);
        box.setStatus(status);
        return box;
    }

    private PrizeFanItem buildItem(Long id, Long boxId, String name, int totalQty, int remainQty) {
        PrizeFanItem item = new PrizeFanItem();
        item.setId(id);
        item.setBoxId(boxId);
        item.setName(name);
        item.setTotalQty(totalQty);
        item.setRemainQty(remainQty);
        return item;
    }
}
