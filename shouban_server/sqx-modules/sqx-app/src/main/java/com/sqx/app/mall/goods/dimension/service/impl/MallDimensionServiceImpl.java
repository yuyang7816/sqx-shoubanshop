package com.sqx.app.mall.goods.dimension.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.mall.goods.dimension.db.service.IMallDimensionService;
import com.sqx.app.mall.goods.dimension.domain.bo.*;
import com.sqx.app.mall.goods.dimension.domain.entity.MallDimension;
import com.sqx.app.mall.goods.dimension.domain.vo.MallDimensionVo;
import com.sqx.app.mall.goods.dimension.service.MallDimensionService;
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
public class MallDimensionServiceImpl implements MallDimensionService {

    @Resource
    private IMallDimensionService iMallDimensionService;

    @Override
    public IPage<MallDimensionVo> page(MallDimensionPageBo bo) {
        Page<MallDimension> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        IPage<MallDimension> iPage = iMallDimensionService.page(page, new LambdaQueryWrapper<MallDimension>()
                .like(StringUtils.isNotBlank(bo.getName()), MallDimension::getName, bo.getName())
                .eq(bo.getStatus() != null, MallDimension::getStatus, bo.getStatus())
                .orderByAsc(MallDimension::getSort)
                .orderByDesc(MallDimension::getId));
        if (CollectionUtils.isEmpty(iPage.getRecords())) {
            return PageUtil.copyPage(iPage, Collections.emptyList());
        }
        return PageUtil.copyPage(iPage, iPage.getRecords().stream().map(this::toVo).collect(Collectors.toList()));
    }

    @Override
    public MallDimensionVo info(MallDimensionInfoBo bo) {
        return toVo(requireDimension(bo.getId()));
    }

    @Override
    public List<MallDimensionVo> listEnabled() {
        List<MallDimension> list = iMallDimensionService.list(new LambdaQueryWrapper<MallDimension>()
                .eq(MallDimension::getStatus, 1)
                .orderByAsc(MallDimension::getSort)
                .orderByDesc(MallDimension::getId));
        return list.stream().map(this::toVo).collect(Collectors.toList());
    }

    @Override
    public void save(MallDimensionSaveBo bo) {
        String name = bo.getName().trim();
        assertNameUnique(name, null);
        MallDimension dimension = new MallDimension();
        dimension.setName(name);
        dimension.setSort(defaultSort(bo.getSort()));
        dimension.setStatus(defaultStatus(bo.getStatus()));
        iMallDimensionService.save(dimension);
    }

    @Override
    public void update(MallDimensionUpdateBo bo) {
        requireDimension(bo.getId());
        String name = bo.getName().trim();
        assertNameUnique(name, bo.getId());
        MallDimension dimension = new MallDimension();
        dimension.setId(bo.getId());
        dimension.setName(name);
        dimension.setSort(defaultSort(bo.getSort()));
        dimension.setStatus(defaultStatus(bo.getStatus()));
        iMallDimensionService.updateById(dimension);
    }

    @Override
    public void delete(MallDimensionInfoBo bo) {
        requireDimension(bo.getId());
        iMallDimensionService.removeById(bo.getId());
    }

    private MallDimension requireDimension(Long id) {
        MallDimension dimension = iMallDimensionService.getById(id);
        if (dimension == null) {
            throw new BizException(AppError.MALL_DIMENSION_NOT_FOUND);
        }
        return dimension;
    }

    private void assertNameUnique(String name, Long excludeId) {
        long count = iMallDimensionService.count(new LambdaQueryWrapper<MallDimension>()
                .eq(MallDimension::getName, name)
                .ne(excludeId != null, MallDimension::getId, excludeId));
        if (count > 0) {
            throw new BizException(AppError.MALL_DIMENSION_NAME_DUPLICATE);
        }
    }

    private int defaultSort(Integer sort) {
        return sort == null ? 0 : sort;
    }

    private int defaultStatus(Integer status) {
        return status == null ? 1 : status;
    }

    private MallDimensionVo toVo(MallDimension dimension) {
        MallDimensionVo vo = new MallDimensionVo();
        BeanUtils.copyProperties(dimension, vo);
        return vo;
    }
}
