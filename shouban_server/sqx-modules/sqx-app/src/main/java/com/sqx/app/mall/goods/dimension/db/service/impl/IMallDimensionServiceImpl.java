package com.sqx.app.mall.goods.dimension.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mall.goods.dimension.db.mapper.MallDimensionMapper;
import com.sqx.app.mall.goods.dimension.db.service.IMallDimensionService;
import com.sqx.app.mall.goods.dimension.domain.entity.MallDimension;
import org.springframework.stereotype.Service;

@Service
public class IMallDimensionServiceImpl extends ServiceImpl<MallDimensionMapper, MallDimension> implements IMallDimensionService {
}
