package com.sqx.app.mall.goods.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mall.goods.domain.bo.*;
import com.sqx.app.mall.goods.domain.entity.MallGoods;
import com.sqx.app.mall.goods.domain.vo.MallGoodsVo;

public interface MallGoodsService {
    void saveInfo(MallGoodsSaveBo bo);
    void updateInfo(MallGoodsUpdateBo bo);
    void delete(MallGoodsInfoBo bo);
    void updateShelf(MallGoodsShelfBo bo);
    IPage<MallGoodsVo> pageInfo(MallGoodsPageBo bo, boolean appOnly);
    MallGoodsVo info(MallGoodsInfoBo bo, boolean appOnly);
    MallGoods getOnShelfGoods(Long goodsId);
}
