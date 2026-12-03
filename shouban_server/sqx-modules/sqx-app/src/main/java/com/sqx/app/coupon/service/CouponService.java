package com.sqx.app.coupon.service;

import com.sqx.app.coupon.domain.entity.UserCoupon;
import com.sqx.app.coupon.domain.vo.CouponTemplateVo;
import com.sqx.app.coupon.domain.vo.UserCouponVo;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {

    List<UserCoupon> listByUser(Long userId, Integer status);

    List<UserCouponVo> listVoByUser(Long userId, Integer status);

    List<CouponTemplateVo> listReceivableTemplates(Long userId);

    long countUsable(Long userId);

    List<UserCoupon> listUsable(Long userId, BigDecimal goodsAmount);

    List<UserCouponVo> listUsableVo(Long userId, BigDecimal goodsAmount);

    void receive(Long userId, Long templateId);

    UserCoupon validateForOrder(Long userId, Long couponId, BigDecimal goodsAmount);

    void redeem(Long couponId, Long orderId);

    void restore(Long couponId, Long orderId);
}
