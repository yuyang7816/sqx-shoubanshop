package com.sqx.app.mall.goods.category.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mall.goods.category.db.mapper.MallCategoryMapper;
import com.sqx.app.mall.goods.category.db.service.IMallCategoryService;
import com.sqx.app.mall.goods.category.domain.entity.MallCategory;
import org.springframework.stereotype.Service;

@Service
public class IMallCategoryServiceImpl extends ServiceImpl<MallCategoryMapper, MallCategory> implements IMallCategoryService {
}
