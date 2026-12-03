package com.sqx.app.collection.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.collection.db.service.IUserCollectionService;
import com.sqx.app.collection.domain.bo.CollectionCheckBo;
import com.sqx.app.collection.domain.bo.CollectionListBo;
import com.sqx.app.collection.domain.bo.CollectionToggleBo;
import com.sqx.app.collection.domain.entity.UserCollection;
import com.sqx.app.collection.domain.vo.UserCollectionVo;
import com.sqx.app.collection.service.CollectionService;
import com.sqx.common.mybatis.utils.PageUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CollectionServiceImpl implements CollectionService {

    @Resource
    private IUserCollectionService iUserCollectionService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Boolean> toggle(Long userId, CollectionToggleBo bo) {
        UserCollection existing = iUserCollectionService.getOne(new LambdaQueryWrapper<UserCollection>()
                .eq(UserCollection::getUserId, userId)
                .eq(UserCollection::getTargetType, bo.getTargetType())
                .eq(UserCollection::getTargetId, bo.getTargetId())
                .last("limit 1"));
        Map<String, Boolean> result = new HashMap<>();
        if (existing != null) {
            iUserCollectionService.removeById(existing.getId());
            result.put("collected", false);
            return result;
        }
        UserCollection collection = new UserCollection();
        collection.setUserId(userId);
        collection.setTargetType(bo.getTargetType());
        collection.setTargetId(bo.getTargetId());
        iUserCollectionService.save(collection);
        result.put("collected", true);
        return result;
    }

    @Override
    public IPage<UserCollectionVo> list(Long userId, CollectionListBo bo) {
        Page<UserCollection> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<UserCollection> wrapper = new LambdaQueryWrapper<UserCollection>()
                .eq(UserCollection::getUserId, userId)
                .orderByDesc(UserCollection::getCreateTime);
        if (bo.getTargetType() != null) {
            wrapper.eq(UserCollection::getTargetType, bo.getTargetType());
        }
        IPage<UserCollection> iPage = iUserCollectionService.page(page, wrapper);
        List<UserCollectionVo> voList = iPage.getRecords().stream().map(item -> {
            UserCollectionVo vo = new UserCollectionVo();
            BeanUtils.copyProperties(item, vo);
            return vo;
        }).collect(Collectors.toList());
        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public Map<String, Boolean> check(Long userId, CollectionCheckBo bo) {
        long count = iUserCollectionService.count(new LambdaQueryWrapper<UserCollection>()
                .eq(UserCollection::getUserId, userId)
                .eq(UserCollection::getTargetType, bo.getTargetType())
                .eq(UserCollection::getTargetId, bo.getTargetId()));
        Map<String, Boolean> result = new HashMap<>();
        result.put("collected", count > 0);
        return result;
    }
}
