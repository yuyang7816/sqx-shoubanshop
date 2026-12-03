package com.sqx.app.collection.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.collection.domain.bo.CollectionCheckBo;
import com.sqx.app.collection.domain.bo.CollectionListBo;
import com.sqx.app.collection.domain.bo.CollectionToggleBo;
import com.sqx.app.collection.domain.vo.UserCollectionVo;

import java.util.Map;

public interface CollectionService {

    Map<String, Boolean> toggle(Long userId, CollectionToggleBo bo);

    IPage<UserCollectionVo> list(Long userId, CollectionListBo bo);

    Map<String, Boolean> check(Long userId, CollectionCheckBo bo);
}
