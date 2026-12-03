package com.sqx.app.welfare.task.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.welfare.task.db.service.IWelfareTaskCategoryService;
import com.sqx.app.welfare.task.domain.bo.WelfareTaskCategoryUpdateBo;
import com.sqx.app.welfare.task.domain.entity.WelfareTaskCategory;
import com.sqx.app.welfare.task.domain.vo.WelfareTaskCategoryVo;
import com.sqx.app.welfare.task.service.WelfareTaskCategoryService;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WelfareTaskCategoryServiceImpl implements WelfareTaskCategoryService {

    private static final Set<Integer> VALID_CATEGORY_IDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(1, 2, 3)));

    @Resource
    private IWelfareTaskCategoryService iWelfareTaskCategoryService;

    @Override
    public List<WelfareTaskCategoryVo> listAll() {
        ensureSeedData();
        List<WelfareTaskCategory> list = iWelfareTaskCategoryService.list(new LambdaQueryWrapper<WelfareTaskCategory>()
                .orderByAsc(WelfareTaskCategory::getSortOrder)
                .orderByAsc(WelfareTaskCategory::getId));
        List<WelfareTaskCategoryVo> result = new ArrayList<>();
        for (WelfareTaskCategory item : list) {
            WelfareTaskCategoryVo vo = new WelfareTaskCategoryVo();
            BeanUtils.copyProperties(item, vo);
            result.add(vo);
        }
        return result;
    }

    @Override
    public void updateNames(WelfareTaskCategoryUpdateBo bo) {
        if (bo.getItems() == null || bo.getItems().size() != 3) {
            throw new BizException(AppError.WELFARE_TASK_CATEGORY_COUNT_INVALID);
        }
        Set<Integer> ids = bo.getItems().stream()
                .map(WelfareTaskCategoryUpdateBo.Item::getId)
                .collect(Collectors.toSet());
        if (!ids.equals(VALID_CATEGORY_IDS)) {
            throw new BizException(AppError.WELFARE_TASK_CATEGORY_INVALID);
        }
        ensureSeedData();
        for (WelfareTaskCategoryUpdateBo.Item item : bo.getItems()) {
            WelfareTaskCategory category = iWelfareTaskCategoryService.getById(item.getId());
            if (category == null) {
                throw new BizException(AppError.WELFARE_TASK_CATEGORY_NOT_FOUND);
            }
            category.setName(StringUtils.trim(item.getName()));
            iWelfareTaskCategoryService.updateById(category);
        }
    }

    @Override
    public void assertValidCategory(Integer category) {
        if (category == null || !VALID_CATEGORY_IDS.contains(category)) {
            throw new BizException(AppError.WELFARE_TASK_CATEGORY_INVALID);
        }
        ensureSeedData();
        if (iWelfareTaskCategoryService.getById(category) == null) {
            throw new BizException(AppError.WELFARE_TASK_CATEGORY_NOT_FOUND);
        }
    }

    private void ensureSeedData() {
        if (iWelfareTaskCategoryService.count() >= 3) {
            return;
        }
        saveIfAbsent(1, "超神任务", 1);
        saveIfAbsent(2, "秋之日常", 2);
        saveIfAbsent(3, "每周任务", 3);
    }

    private void saveIfAbsent(int id, String name, int sortOrder) {
        if (iWelfareTaskCategoryService.getById(id) != null) {
            return;
        }
        WelfareTaskCategory category = new WelfareTaskCategory();
        category.setId(id);
        category.setName(name);
        category.setSortOrder(sortOrder);
        iWelfareTaskCategoryService.save(category);
    }
}
