package com.sqx.app.collection.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.collection.db.mapper.UserCollectionMapper;
import com.sqx.app.collection.db.service.IUserCollectionService;
import com.sqx.app.collection.domain.entity.UserCollection;
import org.springframework.stereotype.Service;

@Service
public class IUserCollectionServiceImpl extends ServiceImpl<UserCollectionMapper, UserCollection>
        implements IUserCollectionService {
}
