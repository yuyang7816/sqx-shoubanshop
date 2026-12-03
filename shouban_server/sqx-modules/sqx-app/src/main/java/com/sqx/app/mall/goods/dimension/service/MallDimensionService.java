package com.sqx.app.mall.goods.dimension.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mall.goods.dimension.domain.bo.*;
import com.sqx.app.mall.goods.dimension.domain.vo.MallDimensionVo;

import java.util.List;

public interface MallDimensionService {

    IPage<MallDimensionVo> page(MallDimensionPageBo bo);

    MallDimensionVo info(MallDimensionInfoBo bo);

    List<MallDimensionVo> listEnabled();

    void save(MallDimensionSaveBo bo);

    void update(MallDimensionUpdateBo bo);

    void delete(MallDimensionInfoBo bo);
}
