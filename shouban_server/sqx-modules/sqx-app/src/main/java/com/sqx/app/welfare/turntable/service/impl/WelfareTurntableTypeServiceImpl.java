package com.sqx.app.welfare.turntable.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.welfare.turntable.db.service.IWelfareTurntableTypeService;
import com.sqx.app.welfare.turntable.domain.bo.WelfareTurntableTypeUpdateBo;
import com.sqx.app.welfare.turntable.domain.entity.WelfareTurntableType;
import com.sqx.app.welfare.turntable.domain.vo.WelfareTurntableTypeVo;
import com.sqx.app.welfare.turntable.service.WelfareTurntableTypeService;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WelfareTurntableTypeServiceImpl implements WelfareTurntableTypeService {

    private static final Set<Integer> VALID_TYPE_IDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(1, 2, 3)));

    @Resource
    private IWelfareTurntableTypeService iWelfareTurntableTypeService;

    @Override
    public List<WelfareTurntableTypeVo> listAll() {
        ensureSeedData();
        List<WelfareTurntableType> list = iWelfareTurntableTypeService.list(new LambdaQueryWrapper<WelfareTurntableType>()
                .orderByAsc(WelfareTurntableType::getSortOrder)
                .orderByAsc(WelfareTurntableType::getId));
        List<WelfareTurntableTypeVo> result = new ArrayList<>();
        for (WelfareTurntableType item : list) {
            WelfareTurntableTypeVo vo = new WelfareTurntableTypeVo();
            BeanUtils.copyProperties(item, vo);
            result.add(vo);
        }
        return result;
    }

    @Override
    public void updateNames(WelfareTurntableTypeUpdateBo bo) {
        if (bo.getItems() == null || bo.getItems().size() != 3) {
            throw new BizException(AppError.WELFARE_TURNTABLE_TYPE_COUNT_INVALID);
        }
        Set<Integer> ids = bo.getItems().stream()
                .map(WelfareTurntableTypeUpdateBo.Item::getId)
                .collect(Collectors.toSet());
        if (!ids.equals(VALID_TYPE_IDS)) {
            throw new BizException(AppError.WELFARE_TURNTABLE_TYPE_INVALID);
        }
        ensureSeedData();
        for (WelfareTurntableTypeUpdateBo.Item item : bo.getItems()) {
            WelfareTurntableType type = iWelfareTurntableTypeService.getById(item.getId());
            if (type == null) {
                throw new BizException(AppError.WELFARE_TURNTABLE_TYPE_NOT_FOUND);
            }
            type.setName(StringUtils.trim(item.getName()));
            iWelfareTurntableTypeService.updateById(type);
        }
    }

    @Override
    public void assertValidType(Integer turntableType) {
        if (turntableType == null || !VALID_TYPE_IDS.contains(turntableType)) {
            throw new BizException(AppError.WELFARE_TURNTABLE_TYPE_INVALID);
        }
        ensureSeedData();
        if (iWelfareTurntableTypeService.getById(turntableType) == null) {
            throw new BizException(AppError.WELFARE_TURNTABLE_TYPE_NOT_FOUND);
        }
    }

    private void ensureSeedData() {
        if (iWelfareTurntableTypeService.count() >= 3) {
            return;
        }
        saveIfAbsent(1, "秋之转盘", 1);
        saveIfAbsent(2, "超神转盘", 2);
        saveIfAbsent(3, "每周转盘", 3);
    }

    private void saveIfAbsent(int id, String name, int sortOrder) {
        if (iWelfareTurntableTypeService.getById(id) != null) {
            return;
        }
        WelfareTurntableType type = new WelfareTurntableType();
        type.setId(id);
        type.setName(name);
        type.setSortOrder(sortOrder);
        iWelfareTurntableTypeService.save(type);
    }
}
