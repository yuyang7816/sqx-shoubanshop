package com.sqx.app.mall.goods.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.mall.goods.db.service.IMallGoodsService;
import com.sqx.app.mall.goods.domain.bo.MallGoodsInfoBo;
import com.sqx.app.mall.goods.domain.bo.MallGoodsPageBo;
import com.sqx.app.mall.goods.domain.bo.MallGoodsShelfBo;
import com.sqx.app.mall.goods.domain.entity.MallGoods;
import com.sqx.app.mall.goods.domain.vo.MallGoodsVo;
import com.sqx.app.mall.goods.service.impl.MallGoodsServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class MallGoodsServiceTest extends BaseUnitTest {

    @InjectMocks
    private MallGoodsServiceImpl mallGoodsService;

    @Mock
    private IMallGoodsService iMallGoodsService;

    @Test
    public void should_return_onShelf_goods_for_app_info() {
        MallGoods goods = buildGoods(1L, 1);
        when(iMallGoodsService.getById(1L)).thenReturn(goods);

        MallGoodsInfoBo bo = new MallGoodsInfoBo();
        bo.setId(1L);
        MallGoodsVo vo = mallGoodsService.info(bo, true);

        assertNotNull(vo);
        assertEquals("测试商品", vo.getName());
    }

    @Test(expected = BizException.class)
    public void should_throw_when_app_info_off_shelf() {
        when(iMallGoodsService.getById(1L)).thenReturn(buildGoods(1L, 0));

        MallGoodsInfoBo bo = new MallGoodsInfoBo();
        bo.setId(1L);
        mallGoodsService.info(bo, true);
    }

    @Test(expected = BizException.class)
    public void should_throw_when_getOnShelfGoods_off_shelf() {
        when(iMallGoodsService.getById(1L)).thenReturn(buildGoods(1L, 0));
        mallGoodsService.getOnShelfGoods(1L);
    }

    @Test
    public void should_update_shelf_status() {
        when(iMallGoodsService.getById(1L)).thenReturn(buildGoods(1L, 1));
        when(iMallGoodsService.updateById(any(MallGoods.class))).thenReturn(true);

        MallGoodsShelfBo bo = new MallGoodsShelfBo();
        bo.setId(1L);
        bo.setStatus(0);
        mallGoodsService.updateShelf(bo);

        ArgumentCaptor<MallGoods> captor = ArgumentCaptor.forClass(MallGoods.class);
        verify(iMallGoodsService).updateById(captor.capture());
        assertEquals(Integer.valueOf(0), captor.getValue().getStatus());
    }

    @Test(expected = BizException.class)
    public void should_throw_when_update_shelf_not_found() {
        when(iMallGoodsService.getById(99L)).thenReturn(null);

        MallGoodsShelfBo bo = new MallGoodsShelfBo();
        bo.setId(99L);
        bo.setStatus(1);
        mallGoodsService.updateShelf(bo);
    }

    @Test
    public void should_page_on_shelf_only_for_app() {
        Page<MallGoods> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(buildGoods(1L, 1)));
        page.setTotal(1);
        when(iMallGoodsService.page(any(), any())).thenReturn(page);

        MallGoodsPageBo bo = new MallGoodsPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        IPage<MallGoodsVo> result = mallGoodsService.pageInfo(bo, true);

        assertEquals(1, result.getRecords().size());
        verify(iMallGoodsService).page(any(), any());
    }

    private MallGoods buildGoods(Long id, int status) {
        MallGoods goods = new MallGoods();
        goods.setId(id);
        goods.setName("测试商品");
        goods.setPrice(new BigDecimal("99.00"));
        goods.setStock(10);
        goods.setStatus(status);
        return goods;
    }
}
