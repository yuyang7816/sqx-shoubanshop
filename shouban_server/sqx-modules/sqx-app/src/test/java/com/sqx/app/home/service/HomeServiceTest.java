package com.sqx.app.home.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.banner.domain.vo.BannerVo;
import com.sqx.app.base.banner.service.BannerService;
import com.sqx.app.home.domain.vo.HomeIndexVo;
import com.sqx.app.home.service.impl.HomeServiceImpl;
import com.sqx.app.mall.goods.domain.vo.MallGoodsVo;
import com.sqx.app.mall.goods.service.MallGoodsService;
import com.sqx.app.prize.fan.domain.vo.PrizeFanPackVo;
import com.sqx.app.prize.fan.service.FanPrizeService;
import com.sqx.app.prize.plus.domain.vo.PrizePlusPackVo;
import com.sqx.app.prize.plus.service.PlusPrizeService;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.system.db.service.ISysConfigService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class HomeServiceTest extends BaseUnitTest {

    @InjectMocks
    private HomeServiceImpl homeService;

    @Mock
    private BannerService bannerService;
    @Mock
    private ISysConfigService iSysConfigService;
    @Mock
    private PlusPrizeService plusPrizeService;
    @Mock
    private FanPrizeService fanPrizeService;
    @Mock
    private MallGoodsService mallGoodsService;

    @Test
    public void should_aggregate_home_index_data() {
        BannerVo banner = new BannerVo();
        banner.setId(1L);
        banner.setName("首页轮播");
        Page<BannerVo> bannerPage = PageUtil.initPage(1L, 20L);
        bannerPage.setRecords(Collections.singletonList(banner));
        bannerPage.setTotal(1);
        when(bannerService.pageInfo(any(), eq(true))).thenReturn(bannerPage);
        when(iSysConfigService.getConfigValue("prot_delivery")).thenReturn("发货须知正文");

        PrizePlusPackVo plusPack = new PrizePlusPackVo();
        plusPack.setId(10L);
        plusPack.setName("PLUS套系");
        Page<PrizePlusPackVo> plusPage = PageUtil.initPage(1L, 20L);
        plusPage.setRecords(Collections.singletonList(plusPack));
        when(plusPrizeService.page(any())).thenReturn(plusPage);

        PrizeFanPackVo fanPack = new PrizeFanPackVo();
        fanPack.setId(20L);
        fanPack.setName("一番赏套系");
        Page<PrizeFanPackVo> fanPage = PageUtil.initPage(1L, 20L);
        fanPage.setRecords(Collections.singletonList(fanPack));
        when(fanPrizeService.page(any())).thenReturn(fanPage);

        MallGoodsVo goods = new MallGoodsVo();
        goods.setId(30L);
        goods.setName("商城商品");
        Page<MallGoodsVo> mallPage = PageUtil.initPage(1L, 20L);
        mallPage.setRecords(Collections.singletonList(goods));
        when(mallGoodsService.pageInfo(any(), eq(true))).thenReturn(mallPage);

        HomeIndexVo vo = homeService.index();

        assertEquals(1, vo.getBanners().size());
        assertEquals(1, vo.getNavList().size());
        assertEquals("发货须知正文", vo.getDeliveryNotice().getContent());
        assertNotNull(vo.getPromoBlocks());
        assertEquals(1, vo.getPlusList().size());
        assertEquals(1, vo.getFanList().size());
        assertEquals(1, vo.getMallList().size());
    }

    @Test
    public void should_returnEmptyLists_when_downstreamPageIsNull() {
        when(bannerService.pageInfo(any(), eq(true))).thenReturn(null);
        when(iSysConfigService.getConfigValue("prot_delivery")).thenReturn(null);
        when(plusPrizeService.page(any())).thenReturn(null);
        when(fanPrizeService.page(any())).thenReturn(null);
        when(mallGoodsService.pageInfo(any(), eq(true))).thenReturn(null);

        HomeIndexVo vo = homeService.index();

        assertNotNull(vo);
        assertEquals(0, vo.getBanners().size());
        assertEquals(0, vo.getNavList().size());
        assertEquals(0, vo.getPlusList().size());
        assertEquals(0, vo.getFanList().size());
        assertEquals(0, vo.getMallList().size());
        assertNotNull(vo.getPromoBlocks());
    }
}
