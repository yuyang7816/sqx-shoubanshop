package com.sqx.app.mall.goods.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mall.goods.db.mapper.MallGoodsMapper;
import com.sqx.app.mall.goods.db.service.IMallGoodsService;
import com.sqx.app.mall.goods.domain.entity.MallGoods;
import org.springframework.stereotype.Service;

@Service
public class IMallGoodsServiceImpl extends ServiceImpl<MallGoodsMapper, MallGoods> implements IMallGoodsService {
}
