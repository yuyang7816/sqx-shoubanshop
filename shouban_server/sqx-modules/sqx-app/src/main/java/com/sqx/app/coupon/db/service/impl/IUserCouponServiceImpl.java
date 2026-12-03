package com.sqx.app.coupon.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.coupon.db.mapper.UserCouponMapper;
import com.sqx.app.coupon.db.service.IUserCouponService;
import com.sqx.app.coupon.domain.entity.UserCoupon;
import org.springframework.stereotype.Service;

@Service
public class IUserCouponServiceImpl extends ServiceImpl<UserCouponMapper, UserCoupon> implements IUserCouponService {
}
