package com.sqx.app.prize.plus.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.prize.plus.db.service.IPrizePlusItemService;
import com.sqx.app.prize.plus.db.service.IPrizePlusPackService;
import com.sqx.app.prize.plus.domain.bo.*;
import com.sqx.app.prize.plus.domain.entity.PrizePlusItem;
import com.sqx.app.prize.plus.domain.entity.PrizePlusPack;
import com.sqx.app.prize.plus.domain.vo.PrizePlusPackVo;
import com.sqx.app.prize.draw.db.mapper.DrawResultMapper;
import com.sqx.app.prize.plus.service.impl.PlusPrizeServiceImpl;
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
public class PlusPrizeServiceTest extends BaseUnitTest {

    @InjectMocks
    private PlusPrizeServiceImpl plusPrizeService;

    @Mock
    private IPrizePlusPackService iPrizePlusPackService;

    @Mock
    private IPrizePlusItemService iPrizePlusItemService;

    @Mock
    private DrawResultMapper drawResultMapper;

    @Test
    public void should_return_onShelf_pack_for_app_info() {
        when(iPrizePlusPackService.getById(1L)).thenReturn(buildPack(1L, 1));
        when(iPrizePlusItemService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(buildItem(1L, "A赏", "10")));

        PrizePlusInfoBo bo = new PrizePlusInfoBo();
        bo.setId(1L);
        PrizePlusPackVo vo = plusPrizeService.info(bo);

        assertNotNull(vo);
        assertEquals("测试PLUS套系", vo.getName());
        assertEquals(1, vo.getItems().size());
    }

    @Test(expected = BizException.class)
    public void should_throw_when_app_info_off_shelf() {
        when(iPrizePlusPackService.getById(1L)).thenReturn(buildPack(1L, 0));

        PrizePlusInfoBo bo = new PrizePlusInfoBo();
        bo.setId(1L);
        plusPrizeService.info(bo);
    }

    @Test
    public void should_page_on_shelf_only_for_app() {
        Page<PrizePlusPack> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(buildPack(1L, 1)));
        page.setTotal(1);
        when(iPrizePlusPackService.page(any(), any())).thenReturn(page);

        PrizePlusPageBo bo = new PrizePlusPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        IPage<PrizePlusPackVo> result = plusPrizeService.page(bo);

        assertEquals(1, result.getRecords().size());
        verify(iPrizePlusPackService).page(any(), any());
    }

    @Test
    public void should_update_pack_shelf_status() {
        when(iPrizePlusPackService.getById(1L)).thenReturn(buildPack(1L, 1));
        when(iPrizePlusPackService.updateById(any(PrizePlusPack.class))).thenReturn(true);

        PrizePlusPackShelfBo bo = new PrizePlusPackShelfBo();
        bo.setId(1L);
        bo.setStatus(0);
        plusPrizeService.updatePackShelf(bo);

        ArgumentCaptor<PrizePlusPack> captor = ArgumentCaptor.forClass(PrizePlusPack.class);
        verify(iPrizePlusPackService).updateById(captor.capture());
        assertEquals(Integer.valueOf(0), captor.getValue().getStatus());
    }

    @Test(expected = BizException.class)
    public void should_throw_when_save_item_probability_exceed() {
        when(iPrizePlusPackService.getById(1L)).thenReturn(buildPack(1L, 1));
        when(iPrizePlusItemService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(buildItem(1L, "A赏", "90")));

        PrizePlusItemSaveBo bo = new PrizePlusItemSaveBo();
        bo.setPackId(1L);
        bo.setName("B赏");
        bo.setProbability(new BigDecimal("20"));
        plusPrizeService.saveItem(bo);
    }

    @Test
    public void should_save_probability_when_total_within_limit() {
        PrizePlusItem itemA = buildItem(1L, "A赏", "30");
        itemA.setPackId(1L);
        PrizePlusItem itemB = buildItem(2L, "B赏", "20");
        itemB.setPackId(1L);
        when(iPrizePlusPackService.getById(1L)).thenReturn(buildPack(1L, 1));
        when(iPrizePlusItemService.list(any(Wrapper.class))).thenReturn(Arrays.asList(itemA, itemB));
        when(iPrizePlusItemService.updateById(any(PrizePlusItem.class))).thenReturn(true);

        PrizePlusProbabilitySaveBo bo = new PrizePlusProbabilitySaveBo();
        bo.setPackId(1L);
        PrizePlusProbabilitySaveBo.ProbabilityItem p1 = new PrizePlusProbabilitySaveBo.ProbabilityItem();
        p1.setId(1L);
        p1.setProbability(new BigDecimal("40"));
        PrizePlusProbabilitySaveBo.ProbabilityItem p2 = new PrizePlusProbabilitySaveBo.ProbabilityItem();
        p2.setId(2L);
        p2.setProbability(new BigDecimal("50"));
        bo.setItems(Arrays.asList(p1, p2));

        plusPrizeService.saveProbability(bo);

        verify(iPrizePlusItemService, times(2)).updateById(any(PrizePlusItem.class));
    }

    @Test(expected = BizException.class)
    public void should_throw_when_batch_probability_exceed() {
        PrizePlusItem itemA = buildItem(1L, "A赏", "30");
        itemA.setPackId(1L);
        PrizePlusItem itemB = buildItem(2L, "B赏", "40");
        itemB.setPackId(1L);
        when(iPrizePlusPackService.getById(1L)).thenReturn(buildPack(1L, 1));
        when(iPrizePlusItemService.list(any(Wrapper.class))).thenReturn(Arrays.asList(itemA, itemB));

        PrizePlusProbabilitySaveBo bo = new PrizePlusProbabilitySaveBo();
        bo.setPackId(1L);
        PrizePlusProbabilitySaveBo.ProbabilityItem p1 = new PrizePlusProbabilitySaveBo.ProbabilityItem();
        p1.setId(1L);
        p1.setProbability(new BigDecimal("60"));
        PrizePlusProbabilitySaveBo.ProbabilityItem p2 = new PrizePlusProbabilitySaveBo.ProbabilityItem();
        p2.setId(2L);
        p2.setProbability(new BigDecimal("50"));
        bo.setItems(Arrays.asList(p1, p2));

        plusPrizeService.saveProbability(bo);
    }

    @Test
    public void should_return_recent_wins_by_pack() {
        PrizePlusInfoBo bo = new PrizePlusInfoBo();
        bo.setId(1L);
        when(iPrizePlusPackService.getById(1L)).thenReturn(buildPack(1L, 1));
        when(drawResultMapper.listRecentPlusBroadcast(1L)).thenReturn(Collections.emptyList());
        List<?> wins = plusPrizeService.recentWins(bo);
        assertNotNull(wins);
        verify(drawResultMapper).listRecentPlusBroadcast(1L);
    }

    private PrizePlusPack buildPack(Long id, int status) {
        PrizePlusPack pack = new PrizePlusPack();
        pack.setId(id);
        pack.setName("测试PLUS套系");
        pack.setPriceSingle(new BigDecimal("19.90"));
        pack.setStatus(status);
        return pack;
    }

    private PrizePlusItem buildItem(Long id, String name, String probability) {
        PrizePlusItem item = new PrizePlusItem();
        item.setId(id);
        item.setName(name);
        item.setProbability(new BigDecimal(probability));
        item.setGoodsType(1);
        return item;
    }
}
