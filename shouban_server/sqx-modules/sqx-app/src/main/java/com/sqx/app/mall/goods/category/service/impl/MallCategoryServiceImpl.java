package com.sqx.app.mall.goods.category.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.mall.goods.category.db.service.IMallCategoryService;
import com.sqx.app.mall.goods.category.domain.bo.*;
import com.sqx.app.mall.goods.category.domain.entity.MallCategory;
import com.sqx.app.mall.goods.category.domain.vo.MallCategoryVo;
import com.sqx.app.mall.goods.category.service.MallCategoryService;
import com.sqx.app.mall.goods.db.service.IMallGoodsService;
import com.sqx.app.mall.goods.domain.entity.MallGoods;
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
public class MallCategoryServiceImpl implements MallCategoryService {

    @Resource
    private IMallCategoryService iMallCategoryService;

    @Resource
    private IMallGoodsService iMallGoodsService;

    @Override
    public IPage<MallCategoryVo> page(MallCategoryPageBo bo) {
        Page<MallCategory> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        IPage<MallCategory> iPage = iMallCategoryService.page(page, new LambdaQueryWrapper<MallCategory>()
                .like(StringUtils.isNotBlank(bo.getName()), MallCategory::getName, bo.getName())
                .eq(bo.getStatus() != null, MallCategory::getStatus, bo.getStatus())
                .orderByAsc(MallCategory::getSort)
                .orderByDesc(MallCategory::getId));
        if (CollectionUtils.isEmpty(iPage.getRecords())) {
            return PageUtil.copyPage(iPage, Collections.emptyList());
        }
        return PageUtil.copyPage(iPage, iPage.getRecords().stream().map(this::toVo).collect(Collectors.toList()));
    }

    @Override
    public MallCategoryVo info(MallCategoryInfoBo bo) {
        return toVo(requireCategory(bo.getId()));
    }

    @Override
    public List<MallCategoryVo> listEnabled() {
        List<MallCategory> list = iMallCategoryService.list(new LambdaQueryWrapper<MallCategory>()
                .eq(MallCategory::getStatus, 1)
                .orderByAsc(MallCategory::getSort)
                .orderByDesc(MallCategory::getId));
        return list.stream().map(this::toVo).collect(Collectors.toList());
    }

    @Override
    public List<MallCategoryVo> listAll() {
        List<MallCategory> list = iMallCategoryService.list(new LambdaQueryWrapper<MallCategory>()
                .orderByAsc(MallCategory::getSort)
                .orderByDesc(MallCategory::getId));
        return list.stream().map(this::toVo).collect(Collectors.toList());
    }

    @Override
    public void save(MallCategorySaveBo bo) {
        String name = bo.getName().trim();
        String code = normalizeCode(bo.getCode());
        assertNameUnique(name, null);
        assertCodeUnique(code, null);
        MallCategory category = new MallCategory();
        category.setName(name);
        category.setCode(code);
        category.setSort(defaultSort(bo.getSort()));
        category.setStatus(defaultStatus(bo.getStatus()));
        iMallCategoryService.save(category);
    }

    @Override
    public void update(MallCategoryUpdateBo bo) {
        MallCategory existing = requireCategory(bo.getId());
        String name = bo.getName().trim();
        String code = normalizeCode(bo.getCode());
        if (!existing.getCode().equals(code)) {
            throw new BizException(AppError.MALL_CATEGORY_CODE_IMMUTABLE);
        }
        assertNameUnique(name, bo.getId());
        MallCategory category = new MallCategory();
        category.setId(bo.getId());
        category.setName(name);
        category.setCode(existing.getCode());
        category.setSort(defaultSort(bo.getSort()));
        category.setStatus(defaultStatus(bo.getStatus()));
        iMallCategoryService.updateById(category);
    }

    @Override
    public void delete(MallCategoryInfoBo bo) {
        MallCategory category = requireCategory(bo.getId());
        long goodsCount = iMallGoodsService.count(new LambdaQueryWrapper<MallGoods>()
                .eq(MallGoods::getCategory, category.getCode()));
        if (goodsCount > 0) {
            throw new BizException(AppError.MALL_CATEGORY_IN_USE);
        }
        iMallCategoryService.removeById(bo.getId());
    }

    private MallCategory requireCategory(Long id) {
        MallCategory category = iMallCategoryService.getById(id);
        if (category == null) {
            throw new BizException(AppError.MALL_CATEGORY_NOT_FOUND);
        }
        return category;
    }

    private void assertNameUnique(String name, Long excludeId) {
        long count = iMallCategoryService.count(new LambdaQueryWrapper<MallCategory>()
                .eq(MallCategory::getName, name)
                .ne(excludeId != null, MallCategory::getId, excludeId));
        if (count > 0) {
            throw new BizException(AppError.MALL_CATEGORY_NAME_DUPLICATE);
        }
    }

    private void assertCodeUnique(String code, Long excludeId) {
        long count = iMallCategoryService.count(new LambdaQueryWrapper<MallCategory>()
                .eq(MallCategory::getCode, code)
                .ne(excludeId != null, MallCategory::getId, excludeId));
        if (count > 0) {
            throw new BizException(AppError.MALL_CATEGORY_CODE_DUPLICATE);
        }
    }

    private String normalizeCode(String code) {
        String normalized = StringUtils.trimToEmpty(code);
        if (StringUtils.isBlank(normalized)) {
            throw new BizException(AppError.MALL_CATEGORY_CODE_INVALID);
        }
        return normalized;
    }

    private int defaultSort(Integer sort) {
        return sort == null ? 0 : sort;
    }

    private int defaultStatus(Integer status) {
        return status == null ? 1 : status;
    }

    private MallCategoryVo toVo(MallCategory category) {
        MallCategoryVo vo = new MallCategoryVo();
        BeanUtils.copyProperties(category, vo);
        return vo;
    }
}
