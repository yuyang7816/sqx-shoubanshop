package com.sqx.app.coupon.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.coupon.db.service.ICouponTemplateService;
import com.sqx.app.coupon.domain.bo.*;
import com.sqx.app.coupon.domain.entity.CouponTemplate;
import com.sqx.app.coupon.domain.vo.CouponTemplateVo;
import com.sqx.app.coupon.service.impl.CouponTemplateServiceImpl;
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
public class CouponTemplateServiceTest extends BaseUnitTest {

    @InjectMocks
    private CouponTemplateServiceImpl couponTemplateService;

    @Mock
    private ICouponTemplateService iCouponTemplateService;

    @Test
    public void should_save_template_with_defaults() {
        CouponTemplateSaveBo bo = new CouponTemplateSaveBo();
        bo.setName("满50减10");
        bo.setAmount(new BigDecimal("10"));
        when(iCouponTemplateService.save(any(CouponTemplate.class))).thenReturn(true);

        couponTemplateService.saveInfo(bo);

        ArgumentCaptor<CouponTemplate> captor = ArgumentCaptor.forClass(CouponTemplate.class);
        verify(iCouponTemplateService).save(captor.capture());
        CouponTemplate saved = captor.getValue();
        assertEquals("满50减10", saved.getName());
        assertEquals(Integer.valueOf(0), saved.getReceivedCount());
        assertEquals(Integer.valueOf(1), saved.getStatus());
        assertEquals(BigDecimal.ZERO, saved.getThreshold());
    }

    @Test
    public void should_page_templates_by_name() {
        CouponTemplate template = buildTemplate(1L);
        Page<CouponTemplate> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(template));
        page.setTotal(1);
        when(iCouponTemplateService.page(any(), any())).thenReturn(page);

        CouponTemplatePageBo bo = new CouponTemplatePageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        bo.setName("满50");
        IPage<CouponTemplateVo> result = couponTemplateService.pageInfo(bo);

        assertEquals(1, result.getRecords().size());
        assertEquals("满50减10", result.getRecords().get(0).getName());
    }

    @Test(expected = BizException.class)
    public void should_throw_when_delete_has_received() {
        when(iCouponTemplateService.getById(1L)).thenReturn(buildTemplate(1L));
        CouponTemplateInfoBo bo = new CouponTemplateInfoBo();
        bo.setId(1L);
        try {
            couponTemplateService.delete(bo);
        } catch (BizException ex) {
            assertEquals(AppError.COUPON_TEMPLATE_CANNOT_DELETE.getMessage(), ex.getMessage());
            throw ex;
        }
    }

    @Test
    public void should_update_status() {
        CouponTemplate template = buildTemplate(1L);
        template.setReceivedCount(0);
        when(iCouponTemplateService.getById(1L)).thenReturn(template);
        when(iCouponTemplateService.updateById(any(CouponTemplate.class))).thenReturn(true);

        CouponTemplateStatusBo bo = new CouponTemplateStatusBo();
        bo.setId(1L);
        bo.setStatus(0);
        couponTemplateService.updateStatus(bo);

        ArgumentCaptor<CouponTemplate> captor = ArgumentCaptor.forClass(CouponTemplate.class);
        verify(iCouponTemplateService).updateById(captor.capture());
        assertEquals(Integer.valueOf(0), captor.getValue().getStatus());
    }

    @Test
    public void should_return_info() {
        when(iCouponTemplateService.getById(1L)).thenReturn(buildTemplate(1L));
        CouponTemplateInfoBo bo = new CouponTemplateInfoBo();
        bo.setId(1L);
        CouponTemplateVo vo = couponTemplateService.info(bo);
        assertNotNull(vo);
        assertEquals("满50减10", vo.getName());
    }

    private CouponTemplate buildTemplate(Long id) {
        CouponTemplate template = new CouponTemplate();
        template.setId(id);
        template.setName("满50减10");
        template.setAmount(new BigDecimal("10"));
        template.setThreshold(new BigDecimal("50"));
        template.setReceivedCount(1);
        template.setStatus(1);
        return template;
    }
}
