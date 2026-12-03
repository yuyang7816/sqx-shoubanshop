package com.sqx.app.coupon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.coupon.db.service.ICouponTemplateService;
import com.sqx.app.coupon.db.service.IUserCouponService;
import com.sqx.app.coupon.domain.entity.CouponTemplate;
import com.sqx.app.coupon.domain.entity.UserCoupon;
import com.sqx.app.coupon.domain.vo.CouponTemplateVo;
import com.sqx.app.coupon.domain.vo.UserCouponVo;
import com.sqx.app.coupon.service.CouponService;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CouponServiceImpl implements CouponService {

    private static final int STATUS_AVAILABLE = 0;
    private static final int STATUS_USED = 1;
    private static final int TEMPLATE_ENABLED = 1;
    private static final int RECEIVE_TYPE_EXCHANGE = 1;

    @Resource
    private IUserCouponService iUserCouponService;
    @Resource
    private ICouponTemplateService iCouponTemplateService;

    @Override
    public List<UserCoupon> listByUser(Long userId, Integer status) {
        return iUserCouponService.list(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(status != null, UserCoupon::getStatus, status)
                .orderByDesc(UserCoupon::getReceiveTime));
    }

    @Override
    public List<UserCouponVo> listVoByUser(Long userId, Integer status) {
        return toVoList(listByUser(userId, status));
    }

    @Override
    public List<CouponTemplateVo> listReceivableTemplates(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        List<CouponTemplate> templates = iCouponTemplateService.list(new LambdaQueryWrapper<CouponTemplate>()
                .eq(CouponTemplate::getStatus, TEMPLATE_ENABLED)
                .and(w -> w.isNull(CouponTemplate::getReceiveType).or().ne(CouponTemplate::getReceiveType, RECEIVE_TYPE_EXCHANGE))
                .and(w -> w.isNull(CouponTemplate::getStartTime).or().le(CouponTemplate::getStartTime, now))
                .and(w -> w.isNull(CouponTemplate::getEndTime).or().ge(CouponTemplate::getEndTime, now))
                .orderByDesc(CouponTemplate::getCreateTime));
        if (CollectionUtils.isEmpty(templates)) {
            return Collections.emptyList();
        }
        Set<Long> receivedTemplateIds = iUserCouponService.list(new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .select(UserCoupon::getTemplateId))
                .stream()
                .map(UserCoupon::getTemplateId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        return templates.stream()
                .filter(t -> !receivedTemplateIds.contains(t.getId()))
                .filter(t -> t.getTotalCount() == null || t.getTotalCount() <= 0
                        || t.getReceivedCount() == null || t.getReceivedCount() < t.getTotalCount())
                .map(this::toTemplateVo)
                .collect(Collectors.toList());
    }

    @Override
    public long countUsable(Long userId) {
        return listUsable(userId, null).size();
    }

    @Override
    public List<UserCoupon> listUsable(Long userId, BigDecimal goodsAmount) {
        return listByUser(userId, STATUS_AVAILABLE).stream()
                .filter(c -> isTemplateValid(loadTemplate(c.getTemplateId())))
                .filter(c -> goodsAmount == null || meetsThreshold(c.getThreshold(), goodsAmount))
                .collect(Collectors.toList());
    }

    @Override
    public List<UserCouponVo> listUsableVo(Long userId, BigDecimal goodsAmount) {
        return toVoList(listUsable(userId, goodsAmount));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receive(Long userId, Long templateId) {
        CouponTemplate template = iCouponTemplateService.getById(templateId);
        assertTemplateReceivable(template);
        if (Objects.equals(template.getReceiveType(), RECEIVE_TYPE_EXCHANGE)) {
            throw new BizException(AppError.PLUS_COIN_EXCHANGE_NOT_AVAILABLE);
        }
        long exists = iUserCouponService.count(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getTemplateId, templateId));
        if (exists > 0) {
            throw new BizException(AppError.COUPON_ALREADY_RECEIVED);
        }
        LocalDateTime now = LocalDateTime.now();
        UserCoupon coupon = new UserCoupon();
        coupon.setUserId(userId);
        coupon.setTemplateId(templateId);
        coupon.setAmount(template.getAmount());
        coupon.setThreshold(template.getThreshold());
        coupon.setStatus(STATUS_AVAILABLE);
        coupon.setReceiveTime(now);
        iUserCouponService.save(coupon);
        iCouponTemplateService.update(new LambdaUpdateWrapper<CouponTemplate>()
                .eq(CouponTemplate::getId, templateId)
                .setSql("received_count = received_count + 1"));
    }

    @Override
    public UserCoupon validateForOrder(Long userId, Long couponId, BigDecimal goodsAmount) {
        if (couponId == null) {
            return null;
        }
        UserCoupon coupon = iUserCouponService.getById(couponId);
        if (coupon == null || !Objects.equals(coupon.getUserId(), userId)) {
            throw new BizException(AppError.COUPON_NOT_AVAILABLE);
        }
        if (!Objects.equals(coupon.getStatus(), STATUS_AVAILABLE)) {
            throw new BizException(AppError.COUPON_NOT_AVAILABLE);
        }
        assertTemplateValid(loadTemplate(coupon.getTemplateId()));
        if (goodsAmount != null && !meetsThreshold(coupon.getThreshold(), goodsAmount)) {
            throw new BizException(AppError.COUPON_THRESHOLD_NOT_MET);
        }
        return coupon;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void redeem(Long couponId, Long orderId) {
        if (couponId == null) {
            return;
        }
        boolean updated = iUserCouponService.update(new LambdaUpdateWrapper<UserCoupon>()
                .eq(UserCoupon::getId, couponId)
                .eq(UserCoupon::getStatus, STATUS_AVAILABLE)
                .set(UserCoupon::getStatus, STATUS_USED)
                .set(UserCoupon::getUsedOrderId, orderId)
                .set(UserCoupon::getUseTime, LocalDateTime.now()));
        if (!updated) {
            throw new BizException(AppError.COUPON_NOT_AVAILABLE);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restore(Long couponId, Long orderId) {
        if (couponId == null || orderId == null) {
            return;
        }
        iUserCouponService.update(new LambdaUpdateWrapper<UserCoupon>()
                .eq(UserCoupon::getId, couponId)
                .eq(UserCoupon::getUsedOrderId, orderId)
                .eq(UserCoupon::getStatus, STATUS_USED)
                .set(UserCoupon::getStatus, STATUS_AVAILABLE)
                .set(UserCoupon::getUsedOrderId, null)
                .set(UserCoupon::getUseTime, null));
    }

    private CouponTemplate loadTemplate(Long templateId) {
        if (templateId == null) {
            return null;
        }
        return iCouponTemplateService.getById(templateId);
    }

    private void assertTemplateReceivable(CouponTemplate template) {
        if (template == null) {
            throw new BizException(AppError.COUPON_TEMPLATE_NOT_FOUND);
        }
        if (!Objects.equals(template.getStatus(), TEMPLATE_ENABLED)) {
            throw new BizException(AppError.COUPON_NOT_AVAILABLE);
        }
        LocalDateTime now = LocalDateTime.now();
        if (template.getStartTime() != null && now.isBefore(template.getStartTime())) {
            throw new BizException(AppError.COUPON_NOT_AVAILABLE);
        }
        if (template.getEndTime() != null && now.isAfter(template.getEndTime())) {
            throw new BizException(AppError.COUPON_NOT_AVAILABLE);
        }
        if (template.getTotalCount() != null && template.getTotalCount() > 0
                && template.getReceivedCount() >= template.getTotalCount()) {
            throw new BizException(AppError.COUPON_NOT_AVAILABLE);
        }
        if (template.getAmount() == null || template.getThreshold() == null) {
            throw new BizException(AppError.COUPON_NOT_AVAILABLE);
        }
    }

    private boolean meetsThreshold(BigDecimal threshold, BigDecimal goodsAmount) {
        if (threshold == null) {
            return false;
        }
        return threshold.compareTo(goodsAmount) <= 0;
    }

    private void assertTemplateValid(CouponTemplate template) {
        if (!isTemplateValid(template)) {
            throw new BizException(AppError.COUPON_NOT_AVAILABLE);
        }
    }

    private boolean isTemplateValid(CouponTemplate template) {
        if (template == null || !Objects.equals(template.getStatus(), TEMPLATE_ENABLED)) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        if (template.getStartTime() != null && now.isBefore(template.getStartTime())) {
            return false;
        }
        return template.getEndTime() == null || !now.isAfter(template.getEndTime());
    }

    private CouponTemplateVo toTemplateVo(CouponTemplate template) {
        CouponTemplateVo vo = new CouponTemplateVo();
        BeanUtils.copyProperties(template, vo);
        return vo;
    }

    private List<UserCouponVo> toVoList(List<UserCoupon> coupons) {
        if (CollectionUtils.isEmpty(coupons)) {
            return Collections.emptyList();
        }
        Set<Long> templateIds = coupons.stream()
                .map(UserCoupon::getTemplateId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, CouponTemplate> templateMap = iCouponTemplateService.listByIds(templateIds).stream()
                .collect(Collectors.toMap(CouponTemplate::getId, t -> t, (a, b) -> a));
        return coupons.stream().map(c -> {
            UserCouponVo vo = new UserCouponVo();
            BeanUtils.copyProperties(c, vo);
            CouponTemplate template = templateMap.get(c.getTemplateId());
            if (template != null) {
                vo.setName(template.getName());
            }
            return vo;
        }).collect(Collectors.toList());
    }
}
