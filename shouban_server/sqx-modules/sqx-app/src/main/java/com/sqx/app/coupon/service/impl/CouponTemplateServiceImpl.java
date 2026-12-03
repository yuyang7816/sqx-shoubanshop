package com.sqx.app.coupon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.coupon.db.service.ICouponTemplateService;
import com.sqx.app.coupon.domain.bo.*;
import com.sqx.app.coupon.domain.entity.CouponTemplate;
import com.sqx.app.coupon.domain.vo.CouponTemplateVo;
import com.sqx.app.coupon.service.CouponTemplateService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CouponTemplateServiceImpl implements CouponTemplateService {

    private static final int STATUS_ENABLED = 1;

    @Resource
    private ICouponTemplateService iCouponTemplateService;

    @Override
    public void saveInfo(CouponTemplateSaveBo bo) {
        CouponTemplate template = new CouponTemplate();
        BeanUtils.copyProperties(bo, template);
        template.setThreshold(defaultThreshold(bo.getThreshold()));
        template.setTotalCount(defaultTotalCount(bo.getTotalCount()));
        template.setReceiveType(defaultReceiveType(bo.getReceiveType()));
        template.setCoinCost(defaultCoinCost(bo.getCoinCost(), bo.getReceiveType()));
        template.setDailyExchangeLimit(defaultDailyLimit(bo.getDailyExchangeLimit()));
        template.setReceivedCount(0);
        template.setStatus(STATUS_ENABLED);
        iCouponTemplateService.save(template);
    }

    @Override
    public void updateInfo(CouponTemplateUpdateBo bo) {
        CouponTemplate existing = requireTemplate(bo.getId());
        CouponTemplate template = new CouponTemplate();
        BeanUtils.copyProperties(bo, template);
        template.setThreshold(defaultThreshold(bo.getThreshold()));
        template.setTotalCount(defaultTotalCount(bo.getTotalCount()));
        template.setReceiveType(defaultReceiveType(bo.getReceiveType()));
        template.setCoinCost(defaultCoinCost(bo.getCoinCost(), bo.getReceiveType()));
        template.setDailyExchangeLimit(defaultDailyLimit(bo.getDailyExchangeLimit()));
        template.setReceivedCount(existing.getReceivedCount());
        iCouponTemplateService.updateById(template);
    }

    @Override
    public void delete(CouponTemplateInfoBo bo) {
        CouponTemplate template = requireTemplate(bo.getId());
        if (template.getReceivedCount() != null && template.getReceivedCount() > 0) {
            throw new BizException(AppError.COUPON_TEMPLATE_CANNOT_DELETE);
        }
        iCouponTemplateService.removeById(bo.getId());
    }

    @Override
    public void updateStatus(CouponTemplateStatusBo bo) {
        requireTemplate(bo.getId());
        CouponTemplate template = new CouponTemplate();
        template.setId(bo.getId());
        template.setStatus(bo.getStatus());
        iCouponTemplateService.updateById(template);
    }

    @Override
    public IPage<CouponTemplateVo> pageInfo(CouponTemplatePageBo bo) {
        Page<CouponTemplate> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<CouponTemplate> wrapper = new LambdaQueryWrapper<CouponTemplate>()
                .like(StringUtils.isNotBlank(bo.getName()), CouponTemplate::getName, bo.getName())
                .eq(bo.getStatus() != null, CouponTemplate::getStatus, bo.getStatus())
                .orderByDesc(CouponTemplate::getCreateTime);
        return toVoPage(iCouponTemplateService.page(page, wrapper));
    }

    @Override
    public CouponTemplateVo info(CouponTemplateInfoBo bo) {
        CouponTemplate template = requireTemplate(bo.getId());
        CouponTemplateVo vo = new CouponTemplateVo();
        BeanUtils.copyProperties(template, vo);
        return vo;
    }

    private CouponTemplate requireTemplate(Long id) {
        CouponTemplate template = iCouponTemplateService.getById(id);
        if (template == null) {
            throw new BizException(AppError.COUPON_TEMPLATE_NOT_FOUND);
        }
        return template;
    }

    private BigDecimal defaultThreshold(BigDecimal threshold) {
        return threshold == null ? BigDecimal.ZERO : threshold;
    }

    private Integer defaultTotalCount(Integer totalCount) {
        return totalCount == null ? 0 : totalCount;
    }

    private Integer defaultReceiveType(Integer receiveType) {
        return receiveType == null ? 0 : receiveType;
    }

    private Integer defaultCoinCost(Integer coinCost, Integer receiveType) {
        if (receiveType != null && receiveType == 1) {
            return coinCost == null ? 0 : coinCost;
        }
        return 0;
    }

    private Integer defaultDailyLimit(Integer dailyLimit) {
        return dailyLimit == null ? 0 : dailyLimit;
    }

    private IPage<CouponTemplateVo> toVoPage(IPage<CouponTemplate> iPage) {
        List<CouponTemplateVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (CouponTemplate record : iPage.getRecords()) {
                CouponTemplateVo vo = new CouponTemplateVo();
                BeanUtils.copyProperties(record, vo);
                voList.add(vo);
            }
        }
        return PageUtil.copyPage(iPage, voList);
    }
}
