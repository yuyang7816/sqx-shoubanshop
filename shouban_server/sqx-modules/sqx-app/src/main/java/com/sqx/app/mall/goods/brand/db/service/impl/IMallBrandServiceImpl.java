package com.sqx.app.mall.goods.brand.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mall.goods.brand.db.mapper.MallBrandMapper;
import com.sqx.app.mall.goods.brand.db.service.IMallBrandService;
import com.sqx.app.mall.goods.brand.domain.entity.MallBrand;
import org.springframework.stereotype.Service;

@Service
public class IMallBrandServiceImpl extends ServiceImpl<MallBrandMapper, MallBrand> implements IMallBrandService {
}
