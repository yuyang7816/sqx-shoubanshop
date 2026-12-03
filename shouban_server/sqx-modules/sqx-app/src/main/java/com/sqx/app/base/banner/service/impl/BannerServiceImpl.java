package com.sqx.app.base.banner.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.banner.domain.bo.*;
import com.sqx.app.base.banner.domain.vo.BannerVo;
import com.sqx.app.base.banner.enums.BannerClassify;
import com.sqx.app.base.banner.service.BannerService;
import com.sqx.app.base.enums.AppError;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.system.db.entity.Banner;
import com.sqx.system.db.service.IBannerService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author chengming
 * @since 2025/5/16
 */
@Service
public class BannerServiceImpl implements BannerService {

    private static final int STATE_NORMAL = 1;

    @Resource
    private IBannerService iBannerService;

    @Override
    public void saveInfo(BannerSaveBo bannerSaveBo) {
        requireValidClassify(bannerSaveBo.getClassify());
        Banner banner = new Banner();
        BeanUtils.copyProperties(bannerSaveBo, banner);
        banner.setState(STATE_NORMAL);

        iBannerService.save(banner);
    }

    @Override
    public IPage<BannerVo> pageInfo(BannerPageBo bannerPageBo, boolean appOnly) {
        Page<Banner> initPage = PageUtil.initPage(bannerPageBo.getPage(), bannerPageBo.getLimit());

        QueryWrapper<Banner> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .like(!appOnly && StringUtils.isNotBlank(bannerPageBo.getName()), Banner::getName, bannerPageBo.getName())
                .eq(Objects.nonNull(bannerPageBo.getClassify()), Banner::getClassify, bannerPageBo.getClassify())
                .eq(appOnly, Banner::getState, STATE_NORMAL)
                .eq(!appOnly && Objects.nonNull(bannerPageBo.getState()), Banner::getState, bannerPageBo.getState())
                .orderByDesc(Banner::getSort)
                .orderByDesc(Banner::getId);

        IPage<Banner> iPage = iBannerService.page(initPage, queryWrapper);
        List<BannerVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (Banner record : iPage.getRecords()) {
                BannerVo vo = new BannerVo();
                BeanUtils.copyProperties(record, vo);

                voList.add(vo);
            }
        }

        IPage<BannerVo> voIPage = PageUtil.copyPage(iPage, voList);
        return voIPage;
    }

    @Override
    public BannerVo info(BannerInfoBo bannerInfoBo) {
        Banner banner = iBannerService.getById(bannerInfoBo.getId());
        if (Objects.isNull(banner)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }

        BannerVo vo = new BannerVo();
        BeanUtils.copyProperties(banner, vo);
        return vo;
    }

    @Override
    public void updateInfo(BannerUpdateBo bannerUpdateBo) {
        requireValidClassify(bannerUpdateBo.getClassify());
        Banner banner = new Banner();
        BeanUtils.copyProperties(bannerUpdateBo, banner);

        iBannerService.updateById(banner);
    }

    @Override
    public void delete(BannerInfoBo bannerInfoBo) {
        iBannerService.removeById(bannerInfoBo.getId());
    }

    @Override
    public void updateState(BannerUpdateStateBo bannerUpdateStateBo) {
        UpdateWrapper<Banner> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", bannerUpdateStateBo.getId())
                .set("state", bannerUpdateStateBo.getState());

        iBannerService.update(new Banner(), updateWrapper);
    }

    private void requireValidClassify(Integer classify) {
        if (!BannerClassify.isValid(classify)) {
            throw new BizException("Banner 分类仅支持 1~4");
        }
    }
}
