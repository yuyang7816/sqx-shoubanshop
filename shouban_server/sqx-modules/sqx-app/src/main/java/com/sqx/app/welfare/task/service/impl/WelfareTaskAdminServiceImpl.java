package com.sqx.app.welfare.task.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.welfare.task.db.service.IWelfareTaskService;
import com.sqx.app.welfare.task.domain.bo.*;
import com.sqx.app.welfare.task.domain.entity.WelfareTask;
import com.sqx.app.welfare.task.domain.vo.WelfareTaskAdminVo;
import com.sqx.app.welfare.support.WelfareTaskCodes;
import com.sqx.app.welfare.task.service.WelfareTaskAdminService;
import com.sqx.app.welfare.task.service.WelfareTaskCategoryService;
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
public class WelfareTaskAdminServiceImpl implements WelfareTaskAdminService {

    @Resource
    private IWelfareTaskService iWelfareTaskService;
    @Resource
    private WelfareTaskCategoryService welfareTaskCategoryService;

    @Override
    public IPage<WelfareTaskAdminVo> page(WelfareTaskAdminPageBo bo) {
        Page<WelfareTask> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<WelfareTask> wrapper = new LambdaQueryWrapper<WelfareTask>()
                .like(StringUtils.isNotBlank(bo.getTitle()), WelfareTask::getTitle, bo.getTitle())
                .eq(StringUtils.isNotBlank(bo.getTaskCode()), WelfareTask::getTaskCode, bo.getTaskCode())
                .eq(bo.getRewardType() != null, WelfareTask::getRewardType, bo.getRewardType())
                .eq(bo.getCategory() != null, WelfareTask::getCategory, bo.getCategory())
                .orderByAsc(WelfareTask::getCategory)
                .orderByAsc(WelfareTask::getSortOrder)
                .orderByAsc(WelfareTask::getId);
        return toVoPage(iWelfareTaskService.page(page, wrapper));
    }

    @Override
    public WelfareTaskAdminVo info(WelfareTaskAdminInfoBo bo) {
        return toVo(requireTask(bo.getId()));
    }

    @Override
    public void save(WelfareTaskAdminSaveBo bo) {
        welfareTaskCategoryService.assertValidCategory(bo.getCategory());
        WelfareTaskCodes.assertSupported(bo.getTaskCode());
        assertTaskCodeUnique(bo.getTaskCode(), null);
        WelfareTask task = new WelfareTask();
        BeanUtils.copyProperties(bo, task);
        task.setDailyLimit(defaultDailyLimit(bo.getDailyLimit()));
        iWelfareTaskService.save(task);
    }

    @Override
    public void update(WelfareTaskAdminUpdateBo bo) {
        requireTask(bo.getId());
        welfareTaskCategoryService.assertValidCategory(bo.getCategory());
        WelfareTaskCodes.assertSupported(bo.getTaskCode());
        assertTaskCodeUnique(bo.getTaskCode(), bo.getId());
        WelfareTask task = new WelfareTask();
        BeanUtils.copyProperties(bo, task);
        task.setDailyLimit(defaultDailyLimit(bo.getDailyLimit()));
        iWelfareTaskService.updateById(task);
    }

    @Override
    public void delete(WelfareTaskAdminInfoBo bo) {
        requireTask(bo.getId());
        iWelfareTaskService.removeById(bo.getId());
    }

    private WelfareTask requireTask(Long id) {
        WelfareTask task = iWelfareTaskService.getById(id);
        if (task == null) {
            throw new BizException(AppError.WELFARE_TASK_NOT_FOUND);
        }
        return task;
    }

    private void assertTaskCodeUnique(String taskCode, Long excludeId) {
        if (StringUtils.isBlank(taskCode)) {
            return;
        }
        LambdaQueryWrapper<WelfareTask> wrapper = new LambdaQueryWrapper<WelfareTask>()
                .eq(WelfareTask::getTaskCode, taskCode.trim());
        if (excludeId != null) {
            wrapper.ne(WelfareTask::getId, excludeId);
        }
        if (iWelfareTaskService.count(wrapper) > 0) {
            throw new BizException(AppError.WELFARE_TASK_CODE_DUPLICATE);
        }
    }

    private Integer defaultDailyLimit(Integer dailyLimit) {
        return dailyLimit == null || dailyLimit < 1 ? 1 : dailyLimit;
    }

    private WelfareTaskAdminVo toVo(WelfareTask task) {
        WelfareTaskAdminVo vo = new WelfareTaskAdminVo();
        BeanUtils.copyProperties(task, vo);
        return vo;
    }

    private IPage<WelfareTaskAdminVo> toVoPage(IPage<WelfareTask> iPage) {
        List<WelfareTaskAdminVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (WelfareTask record : iPage.getRecords()) {
                voList.add(toVo(record));
            }
        }
        return PageUtil.copyPage(iPage, voList);
    }
}
