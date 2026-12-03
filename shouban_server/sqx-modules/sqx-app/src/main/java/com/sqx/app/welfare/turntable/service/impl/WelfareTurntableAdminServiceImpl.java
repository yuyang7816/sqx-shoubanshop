package com.sqx.app.welfare.turntable.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.welfare.turntable.db.service.IWelfareTurntablePrizeService;
import com.sqx.app.welfare.turntable.domain.bo.*;
import com.sqx.app.welfare.turntable.domain.entity.WelfareTurntablePrize;
import com.sqx.app.welfare.turntable.domain.vo.TurntablePrizeVo;
import com.sqx.app.welfare.turntable.service.WelfareTurntableAdminService;
import com.sqx.app.welfare.turntable.service.WelfareTurntableTypeService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WelfareTurntableAdminServiceImpl implements WelfareTurntableAdminService {

    @Resource
    private IWelfareTurntablePrizeService iWelfareTurntablePrizeService;
    @Resource
    private WelfareTurntableTypeService welfareTurntableTypeService;

    @Override
    public IPage<TurntablePrizeVo> page(WelfareTurntableAdminPageBo bo) {
        Page<WelfareTurntablePrize> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        return toVoPage(iWelfareTurntablePrizeService.page(page, buildQueryWrapper(bo)));
    }

    @Override
    public List<TurntablePrizeVo> listAll(WelfareTurntableAdminPageBo bo) {
        WelfareTurntableAdminPageBo query = bo == null ? new WelfareTurntableAdminPageBo() : bo;
        return iWelfareTurntablePrizeService.list(buildQueryWrapper(query))
                .stream()
                .map(this::toVo)
                .collect(Collectors.toList());
    }

    @Override
    public TurntablePrizeVo info(WelfareTurntableAdminInfoBo bo) {
        return toVo(requirePrize(bo.getId()));
    }

    @Override
    public void save(WelfareTurntableAdminSaveBo bo) {
        welfareTurntableTypeService.assertValidType(bo.getTurntableType());
        WelfareTurntablePrize prize = new WelfareTurntablePrize();
        BeanUtils.copyProperties(bo, prize);
        prize.setProbability(defaultProbability(bo.getProbability()));
        prize.setSort(defaultSort(bo.getSort()));
        iWelfareTurntablePrizeService.save(prize);
    }

    @Override
    public void update(WelfareTurntableAdminUpdateBo bo) {
        requirePrize(bo.getId());
        welfareTurntableTypeService.assertValidType(bo.getTurntableType());
        WelfareTurntablePrize prize = new WelfareTurntablePrize();
        BeanUtils.copyProperties(bo, prize);
        prize.setProbability(defaultProbability(bo.getProbability()));
        prize.setSort(defaultSort(bo.getSort()));
        iWelfareTurntablePrizeService.updateById(prize);
    }

    @Override
    public void delete(WelfareTurntableAdminInfoBo bo) {
        requirePrize(bo.getId());
        iWelfareTurntablePrizeService.removeById(bo.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveProbability(WelfareTurntableProbabilitySaveBo bo) {
        for (WelfareTurntableProbabilitySaveBo.ProbabilityItem item : bo.getItems()) {
            requirePrize(item.getId());
            WelfareTurntablePrize prize = new WelfareTurntablePrize();
            prize.setId(item.getId());
            prize.setProbability(defaultProbability(item.getProbability()));
            iWelfareTurntablePrizeService.updateById(prize);
        }
    }

    private LambdaQueryWrapper<WelfareTurntablePrize> buildQueryWrapper(WelfareTurntableAdminPageBo bo) {
        return buildOrderWrapper()
                .like(StringUtils.isNotBlank(bo.getName()), WelfareTurntablePrize::getName, bo.getName())
                .eq(bo.getPrizeType() != null, WelfareTurntablePrize::getPrizeType, bo.getPrizeType())
                .eq(bo.getTurntableType() != null, WelfareTurntablePrize::getTurntableType, bo.getTurntableType());
    }

    private LambdaQueryWrapper<WelfareTurntablePrize> buildOrderWrapper() {
        return new LambdaQueryWrapper<WelfareTurntablePrize>()
                .orderByAsc(WelfareTurntablePrize::getTurntableType)
                .orderByAsc(WelfareTurntablePrize::getSort)
                .orderByAsc(WelfareTurntablePrize::getId);
    }

    private WelfareTurntablePrize requirePrize(Long id) {
        WelfareTurntablePrize prize = iWelfareTurntablePrizeService.getById(id);
        if (prize == null) {
            throw new BizException(AppError.WELFARE_TURNTABLE_PRIZE_NOT_FOUND);
        }
        return prize;
    }

    private BigDecimal defaultProbability(BigDecimal probability) {
        return probability == null ? BigDecimal.ZERO : probability;
    }

    private Integer defaultSort(Integer sort) {
        return sort == null ? 0 : sort;
    }

    private TurntablePrizeVo toVo(WelfareTurntablePrize prize) {
        TurntablePrizeVo vo = new TurntablePrizeVo();
        BeanUtils.copyProperties(prize, vo);
        return vo;
    }

    private IPage<TurntablePrizeVo> toVoPage(IPage<WelfareTurntablePrize> iPage) {
        List<TurntablePrizeVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (WelfareTurntablePrize record : iPage.getRecords()) {
                voList.add(toVo(record));
            }
        }
        return PageUtil.copyPage(iPage, voList);
    }
}
