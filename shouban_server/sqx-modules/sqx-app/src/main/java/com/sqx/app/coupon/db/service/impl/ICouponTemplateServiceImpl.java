package com.sqx.app.coupon.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.coupon.db.mapper.CouponTemplateMapper;
import com.sqx.app.coupon.db.service.ICouponTemplateService;
import com.sqx.app.coupon.domain.entity.CouponTemplate;
import org.springframework.stereotype.Service;

@Service
public class ICouponTemplateServiceImpl extends ServiceImpl<CouponTemplateMapper, CouponTemplate> implements ICouponTemplateService {
}
