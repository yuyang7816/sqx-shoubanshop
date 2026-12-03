package com.sqx.app.mall.goods.brand.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mall.goods.brand.domain.bo.*;
import com.sqx.app.mall.goods.brand.domain.vo.MallBrandVo;

import java.util.List;

public interface MallBrandService {

    IPage<MallBrandVo> page(MallBrandPageBo bo);

    MallBrandVo info(MallBrandInfoBo bo);

    List<MallBrandVo> listEnabled();

    void save(MallBrandSaveBo bo);

    void update(MallBrandUpdateBo bo);

    void delete(MallBrandInfoBo bo);
}
