package com.sqx.app.welfare.cdk.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.welfare.cdk.db.service.IWelfareCdkService;
import com.sqx.app.welfare.cdk.domain.bo.*;
import com.sqx.app.welfare.cdk.domain.entity.WelfareCdk;
import com.sqx.app.welfare.cdk.domain.vo.WelfareCdkAdminVo;
import com.sqx.app.welfare.cdk.service.WelfareCdkAdminService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class WelfareCdkAdminServiceImpl implements WelfareCdkAdminService {

    private static final int STATUS_ENABLED = 1;

    @Resource
    private IWelfareCdkService iWelfareCdkService;

    @Override
    public IPage<WelfareCdkAdminVo> page(WelfareCdkAdminPageBo bo) {
        Page<WelfareCdk> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        String code = StringUtils.trimToNull(bo.getCode());
        LambdaQueryWrapper<WelfareCdk> wrapper = new LambdaQueryWrapper<WelfareCdk>()
                .eq(code != null, WelfareCdk::getCode, code)
                .eq(bo.getStatus() != null, WelfareCdk::getStatus, bo.getStatus())
                .orderByDesc(WelfareCdk::getId);
        return toVoPage(iWelfareCdkService.page(page, wrapper));
    }

    @Override
    public WelfareCdkAdminVo info(WelfareCdkAdminInfoBo bo) {
        return toVo(requireCdk(bo.getId()));
    }

    @Override
    public void save(WelfareCdkAdminSaveBo bo) {
        assertCodeUnique(bo.getCode(), null);
        WelfareCdk cdk = new WelfareCdk();
        BeanUtils.copyProperties(bo, cdk);
        cdk.setCode(bo.getCode().trim());
        cdk.setUsedCount(0);
        cdk.setStatus(bo.getStatus() == null ? STATUS_ENABLED : bo.getStatus());
        iWelfareCdkService.save(cdk);
    }

    @Override
    public void update(WelfareCdkAdminUpdateBo bo) {
        WelfareCdk existing = requireCdk(bo.getId());
        assertCodeUnique(bo.getCode(), bo.getId());
        WelfareCdk cdk = new WelfareCdk();
        BeanUtils.copyProperties(bo, cdk);
        cdk.setCode(existing.getCode());
        cdk.setUsedCount(existing.getUsedCount());
        if (bo.getStatus() == null) {
            cdk.setStatus(existing.getStatus());
        }
        iWelfareCdkService.updateById(cdk);
    }

    @Override
    public void delete(WelfareCdkAdminInfoBo bo) {
        WelfareCdk cdk = requireCdk(bo.getId());
        if (cdk.getUsedCount() != null && cdk.getUsedCount() > 0) {
            throw new BizException(AppError.WELFARE_CDK_CANNOT_DELETE);
        }
        iWelfareCdkService.removeById(bo.getId());
    }

    private WelfareCdk requireCdk(Long id) {
        WelfareCdk cdk = iWelfareCdkService.getById(id);
        if (cdk == null) {
            throw new BizException(AppError.WELFARE_CDK_NOT_FOUND);
        }
        return cdk;
    }

    private void assertCodeUnique(String code, Long excludeId) {
        if (StringUtils.isBlank(code)) {
            return;
        }
        LambdaQueryWrapper<WelfareCdk> wrapper = new LambdaQueryWrapper<WelfareCdk>()
                .eq(WelfareCdk::getCode, code.trim());
        if (excludeId != null) {
            wrapper.ne(WelfareCdk::getId, excludeId);
        }
        if (iWelfareCdkService.count(wrapper) > 0) {
            throw new BizException(AppError.WELFARE_CDK_CODE_DUPLICATE);
        }
    }

    private WelfareCdkAdminVo toVo(WelfareCdk cdk) {
        WelfareCdkAdminVo vo = new WelfareCdkAdminVo();
        BeanUtils.copyProperties(cdk, vo);
        return vo;
    }

    private IPage<WelfareCdkAdminVo> toVoPage(IPage<WelfareCdk> iPage) {
        List<WelfareCdkAdminVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (WelfareCdk record : iPage.getRecords()) {
                voList.add(toVo(record));
            }
        }
        return PageUtil.copyPage(iPage, voList);
    }
}
