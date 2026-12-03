package com.sqx.app.coupon.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.coupon.domain.bo.*;
import com.sqx.app.coupon.domain.vo.CouponTemplateVo;

public interface CouponTemplateService {

    void saveInfo(CouponTemplateSaveBo bo);

    void updateInfo(CouponTemplateUpdateBo bo);

    void delete(CouponTemplateInfoBo bo);

    void updateStatus(CouponTemplateStatusBo bo);

    IPage<CouponTemplateVo> pageInfo(CouponTemplatePageBo bo);

    CouponTemplateVo info(CouponTemplateInfoBo bo);
}
