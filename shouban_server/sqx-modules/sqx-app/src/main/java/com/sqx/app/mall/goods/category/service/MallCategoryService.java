package com.sqx.app.mall.goods.category.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mall.goods.category.domain.bo.*;
import com.sqx.app.mall.goods.category.domain.vo.MallCategoryVo;

import java.util.List;

public interface MallCategoryService {

    IPage<MallCategoryVo> page(MallCategoryPageBo bo);

    MallCategoryVo info(MallCategoryInfoBo bo);

    List<MallCategoryVo> listEnabled();

    List<MallCategoryVo> listAll();

    void save(MallCategorySaveBo bo);

    void update(MallCategoryUpdateBo bo);

    void delete(MallCategoryInfoBo bo);
}
