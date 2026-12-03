package com.sqx.app.mall.goods.brand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.mall.goods.brand.db.service.IMallBrandService;
import com.sqx.app.mall.goods.brand.domain.bo.*;
import com.sqx.app.mall.goods.brand.domain.entity.MallBrand;
import com.sqx.app.mall.goods.brand.domain.vo.MallBrandVo;
import com.sqx.app.mall.goods.brand.service.MallBrandService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MallBrandServiceImpl implements MallBrandService {

    @Resource
    private IMallBrandService iMallBrandService;

    @Override
    public IPage<MallBrandVo> page(MallBrandPageBo bo) {
        Page<MallBrand> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        IPage<MallBrand> iPage = iMallBrandService.page(page, new LambdaQueryWrapper<MallBrand>()
                .like(StringUtils.isNotBlank(bo.getName()), MallBrand::getName, bo.getName())
                .eq(bo.getStatus() != null, MallBrand::getStatus, bo.getStatus())
                .orderByAsc(MallBrand::getSort)
                .orderByDesc(MallBrand::getId));
        if (CollectionUtils.isEmpty(iPage.getRecords())) {
            return PageUtil.copyPage(iPage, Collections.emptyList());
        }
        return PageUtil.copyPage(iPage, iPage.getRecords().stream().map(this::toVo).collect(Collectors.toList()));
    }

    @Override
    public MallBrandVo info(MallBrandInfoBo bo) {
        return toVo(requireBrand(bo.getId()));
    }

    @Override
    public List<MallBrandVo> listEnabled() {
        List<MallBrand> list = iMallBrandService.list(new LambdaQueryWrapper<MallBrand>()
                .eq(MallBrand::getStatus, 1)
                .orderByAsc(MallBrand::getSort)
                .orderByDesc(MallBrand::getId));
        return list.stream().map(this::toVo).collect(Collectors.toList());
    }

    @Override
    public void save(MallBrandSaveBo bo) {
        String name = bo.getName().trim();
        assertNameUnique(name, null);
        MallBrand brand = new MallBrand();
        brand.setName(name);
        brand.setLogoUrl(StringUtils.trimToNull(bo.getLogoUrl()));
        brand.setSort(defaultSort(bo.getSort()));
        brand.setStatus(defaultStatus(bo.getStatus()));
        iMallBrandService.save(brand);
    }

    @Override
    public void update(MallBrandUpdateBo bo) {
        requireBrand(bo.getId());
        String name = bo.getName().trim();
        assertNameUnique(name, bo.getId());
        MallBrand brand = new MallBrand();
        brand.setId(bo.getId());
        brand.setName(name);
        brand.setLogoUrl(StringUtils.trimToNull(bo.getLogoUrl()));
        brand.setSort(defaultSort(bo.getSort()));
        brand.setStatus(defaultStatus(bo.getStatus()));
        iMallBrandService.updateById(brand);
    }

    @Override
    public void delete(MallBrandInfoBo bo) {
        requireBrand(bo.getId());
        iMallBrandService.removeById(bo.getId());
    }

    private MallBrand requireBrand(Long id) {
        MallBrand brand = iMallBrandService.getById(id);
        if (brand == null) {
            throw new BizException(AppError.MALL_BRAND_NOT_FOUND);
        }
        return brand;
    }

    private void assertNameUnique(String name, Long excludeId) {
        long count = iMallBrandService.count(new LambdaQueryWrapper<MallBrand>()
                .eq(MallBrand::getName, name)
                .ne(excludeId != null, MallBrand::getId, excludeId));
        if (count > 0) {
            throw new BizException(AppError.MALL_BRAND_NAME_DUPLICATE);
        }
    }

    private int defaultSort(Integer sort) {
        return sort == null ? 0 : sort;
    }

    private int defaultStatus(Integer status) {
        return status == null ? 1 : status;
    }

    private MallBrandVo toVo(MallBrand brand) {
        MallBrandVo vo = new MallBrandVo();
        BeanUtils.copyProperties(brand, vo);
        return vo;
    }
}
