package com.sqx.app.base.banner.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.banner.domain.bo.BannerPageBo;
import com.sqx.app.base.banner.domain.bo.BannerSaveBo;
import com.sqx.app.base.banner.domain.bo.BannerUpdateStateBo;
import com.sqx.app.base.banner.domain.vo.BannerVo;
import com.sqx.app.base.banner.service.impl.BannerServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.system.db.entity.Banner;
import com.sqx.system.db.service.IBannerService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class BannerServiceTest extends BaseUnitTest {

    @InjectMocks
    private BannerServiceImpl bannerService;

    @Mock
    private IBannerService iBannerService;

    @Test
    public void should_filter_normal_state_for_app_page() {
        Banner banner = buildBanner(1L, 1, 1);
        Page<Banner> page = PageUtil.initPage(1L, 20L);
        page.setRecords(Collections.singletonList(banner));
        page.setTotal(1);
        when(iBannerService.page(any(), any())).thenReturn(page);

        BannerPageBo bo = new BannerPageBo();
        bo.setClassify(1);
        IPage<BannerVo> result = bannerService.pageInfo(bo, true);

        assertEquals(1, result.getRecords().size());
        assertEquals("首页轮播1", result.getRecords().get(0).getName());
    }

    @Test(expected = BizException.class)
    public void should_reject_invalid_classify_on_save() {
        BannerSaveBo bo = new BannerSaveBo();
        bo.setName("测试");
        bo.setClassify(5);
        bannerService.saveInfo(bo);
    }

    @Test
    public void should_update_state_by_id() {
        BannerUpdateStateBo bo = new BannerUpdateStateBo();
        bo.setId(9L);
        bo.setState(2);
        when(iBannerService.update(any(), any())).thenReturn(true);

        bannerService.updateState(bo);

        verify(iBannerService).update(any(Banner.class), any(UpdateWrapper.class));
    }

    private Banner buildBanner(Long id, Integer classify, Integer state) {
        Banner banner = new Banner();
        banner.setId(id);
        banner.setName("首页轮播1");
        banner.setClassify(classify);
        banner.setState(state);
        banner.setSort(100);
        return banner;
    }
}
