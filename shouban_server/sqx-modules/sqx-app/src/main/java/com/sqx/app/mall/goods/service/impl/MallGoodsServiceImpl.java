package com.sqx.app.mall.goods.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.mall.goods.db.service.IMallGoodsService;
import com.sqx.app.mall.goods.domain.bo.*;
import com.sqx.app.mall.goods.domain.entity.MallGoods;
import com.sqx.app.mall.goods.domain.vo.MallGoodsVo;
import com.sqx.app.mall.goods.service.MallGoodsService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class MallGoodsServiceImpl implements MallGoodsService {

    private static final int ON_SHELF = 1;

    @Resource
    private IMallGoodsService iMallGoodsService;

    @Override
    public void saveInfo(MallGoodsSaveBo bo) {
        MallGoods goods = new MallGoods();
        BeanUtils.copyProperties(bo, goods);
        goods.setStatus(ON_SHELF);
        goods.setSales(0);
        if (goods.getStock() == null) {
            goods.setStock(0);
        }
        iMallGoodsService.save(goods);
    }

    @Override
    public void updateInfo(MallGoodsUpdateBo bo) {
        requireGoods(bo.getId());
        MallGoods goods = new MallGoods();
        BeanUtils.copyProperties(bo, goods);
        iMallGoodsService.updateById(goods);
    }

    @Override
    public void delete(MallGoodsInfoBo bo) {
        requireGoods(bo.getId());
        iMallGoodsService.removeById(bo.getId());
    }

    @Override
    public void updateShelf(MallGoodsShelfBo bo) {
        requireGoods(bo.getId());
        MallGoods goods = new MallGoods();
        goods.setId(bo.getId());
        goods.setStatus(bo.getStatus());
        iMallGoodsService.updateById(goods);
    }

    @Override
    public IPage<MallGoodsVo> pageInfo(MallGoodsPageBo bo, boolean appOnly) {
        Page<MallGoods> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<MallGoods> wrapper = new QueryWrapper<>();
        wrapper.lambda()
                .eq(appOnly, MallGoods::getStatus, ON_SHELF)
                .eq(!appOnly && bo.getStatus() != null, MallGoods::getStatus, bo.getStatus())
                .eq(StringUtils.isNotBlank(bo.getCategory()), MallGoods::getCategory, bo.getCategory())
                .like(!appOnly && StringUtils.isNotBlank(bo.getName()), MallGoods::getName, bo.getName())
                .and(StringUtils.isNotBlank(bo.getKeyword()), w -> w
                        .like(MallGoods::getName, bo.getKeyword())
                        .or().like(MallGoods::getTag, bo.getKeyword()));
        if ("sales".equalsIgnoreCase(bo.getSortField())) {
            wrapper.orderBy(true, "asc".equalsIgnoreCase(bo.getSortOrder()), "sales");
        } else if ("price".equalsIgnoreCase(bo.getSortField())) {
            wrapper.orderBy(true, "asc".equalsIgnoreCase(bo.getSortOrder()), "price");
        } else if (appOnly) {
            wrapper.lambda().orderByDesc(MallGoods::getSort).orderByDesc(MallGoods::getCreateTime);
        } else {
            wrapper.lambda().orderByDesc(MallGoods::getCreateTime);
        }
        return toVoPage(iMallGoodsService.page(page, wrapper));
    }

    @Override
    public MallGoodsVo info(MallGoodsInfoBo bo, boolean appOnly) {
        MallGoods goods = iMallGoodsService.getById(bo.getId());
        if (goods == null || (appOnly && !Objects.equals(goods.getStatus(), ON_SHELF))) {
            throw new BizException(AppError.GOODS_NOT_FOUND);
        }
        MallGoodsVo vo = new MallGoodsVo();
        BeanUtils.copyProperties(goods, vo);
        return vo;
    }

    @Override
    public MallGoods getOnShelfGoods(Long goodsId) {
        MallGoods goods = iMallGoodsService.getById(goodsId);
        if (goods == null || !Objects.equals(goods.getStatus(), ON_SHELF)) {
            throw new BizException(AppError.GOODS_OFF_SHELF);
        }
        return goods;
    }

    private MallGoods requireGoods(Long id) {
        MallGoods goods = iMallGoodsService.getById(id);
        if (goods == null) {
            throw new BizException(AppError.GOODS_NOT_FOUND);
        }
        return goods;
    }

    private IPage<MallGoodsVo> toVoPage(IPage<MallGoods> iPage) {
        List<MallGoodsVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (MallGoods record : iPage.getRecords()) {
                MallGoodsVo vo = new MallGoodsVo();
                BeanUtils.copyProperties(record, vo);
                voList.add(vo);
            }
        }
        return PageUtil.copyPage(iPage, voList);
    }
}
