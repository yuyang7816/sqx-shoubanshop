package com.sqx.app.coin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.coin.domain.bo.PlusCoinExchangeCouponBo;
import com.sqx.app.coin.domain.bo.PlusCoinExchangeTurntableBo;
import com.sqx.app.coin.domain.vo.PlusCoinExchangeConfigVo;
import com.sqx.app.coin.domain.vo.PlusCoinExchangeCouponVo;
import com.sqx.app.coin.domain.vo.PlusCoinExchangeTurntableVo;
import com.sqx.app.coin.service.PlusCoinExchangeService;
import com.sqx.app.coin.support.PlusCoinConfigSupport;
import com.sqx.app.coin.support.PlusCoinSpendSupport;
import com.sqx.app.coupon.db.service.ICouponTemplateService;
import com.sqx.app.coupon.db.service.IUserCouponService;
import com.sqx.app.coupon.domain.entity.CouponTemplate;
import com.sqx.app.coupon.domain.entity.UserCoupon;
import com.sqx.app.coupon.domain.vo.UserCouponVo;
import com.sqx.app.welfare.support.WelfareRewardGranter;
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
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class PlusCoinExchangeServiceImpl implements PlusCoinExchangeService {

    private static final int RECEIVE_TYPE_EXCHANGE = 1;
    private static final int TEMPLATE_ENABLED = 1;
    private static final int COUPON_AVAILABLE = 0;

    @Resource
    private PlusCoinConfigSupport plusCoinConfigSupport;
    @Resource
    private PlusCoinSpendSupport plusCoinSpendSupport;
    @Resource
    private ICouponTemplateService iCouponTemplateService;
    @Resource
    private IUserCouponService iUserCouponService;
    @Resource
    private WelfareRewardGranter welfareRewardGranter;

    @Override
    public PlusCoinExchangeConfigVo config(Long userId) {
        PlusCoinExchangeConfigVo vo = new PlusCoinExchangeConfigVo();
        vo.setBalance(plusCoinSpendSupport.readBalance(userId));
        vo.setCoinsPerYuan(plusCoinConfigSupport.coinsPerYuan());
        vo.setFreightMaxDeductRatio(plusCoinConfigSupport.freightMaxDeductRatio());
        vo.setTurntableCost(plusCoinConfigSupport.turntableCost());
        vo.setTurntableDailyMax(plusCoinConfigSupport.turntableDailyMax());
        vo.setTurntableTodayUsed(plusCoinSpendSupport.sumBizCountToday(userId, WelfareRewardGranter.BIZ_EXCHANGE_TURNTABLE));
        vo.setTurntableChance(welfareRewardGranter.getTurntableChance(userId, 1));
        vo.setCoupons(listExchangeCoupons(userId, vo.getBalance()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserCouponVo exchangeCoupon(Long userId, PlusCoinExchangeCouponBo bo) {
        CouponTemplate template = requireExchangeTemplate(bo.getTemplateId());
        assertTemplateAvailable(template);

        int coinCost = defaultCoinCost(template.getCoinCost());
        BigDecimal balance = plusCoinSpendSupport.readBalance(userId);
        if (balance.compareTo(BigDecimal.valueOf(coinCost)) < 0) {
            throw new BizException(AppError.PLUS_COIN_BALANCE_NOT_ENOUGH);
        }

        int dailyLimit = defaultDailyLimit(template.getDailyExchangeLimit());
        if (dailyLimit > 0) {
            int todayCount = plusCoinSpendSupport.countBizToday(userId, WelfareRewardGranter.BIZ_EXCHANGE_COUPON, template.getId());
            if (todayCount >= dailyLimit) {
                throw new BizException(AppError.PLUS_COIN_EXCHANGE_DAILY_LIMIT);
            }
        }

        plusCoinSpendSupport.consume(userId, BigDecimal.valueOf(coinCost),
                WelfareRewardGranter.BIZ_EXCHANGE_COUPON, template.getId(),
                "兑换优惠券：" + template.getName());

        LocalDateTime now = LocalDateTime.now();
        UserCoupon coupon = new UserCoupon();
        coupon.setUserId(userId);
        coupon.setTemplateId(template.getId());
        coupon.setAmount(template.getAmount());
        coupon.setThreshold(template.getThreshold());
        coupon.setStatus(COUPON_AVAILABLE);
        coupon.setReceiveTime(now);
        iUserCouponService.save(coupon);

        iCouponTemplateService.update(new LambdaUpdateWrapper<CouponTemplate>()
                .eq(CouponTemplate::getId, template.getId())
                .setSql("received_count = received_count + 1"));

        UserCouponVo vo = new UserCouponVo();
        BeanUtils.copyProperties(coupon, vo);
        vo.setName(template.getName());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlusCoinExchangeTurntableVo exchangeTurntable(Long userId, PlusCoinExchangeTurntableBo bo) {
        int count = bo.getCount() == null ? 1 : bo.getCount();
        int costPerSpin = plusCoinConfigSupport.turntableCost();
        int dailyMax = plusCoinConfigSupport.turntableDailyMax();
        int todayUsed = plusCoinSpendSupport.sumBizCountToday(userId, WelfareRewardGranter.BIZ_EXCHANGE_TURNTABLE);
        if (dailyMax > 0 && todayUsed + count > dailyMax) {
            throw new BizException(AppError.PLUS_COIN_EXCHANGE_DAILY_LIMIT);
        }

        BigDecimal totalCost = BigDecimal.valueOf((long) costPerSpin * count);
        if (plusCoinSpendSupport.readBalance(userId).compareTo(totalCost) < 0) {
            throw new BizException(AppError.PLUS_COIN_BALANCE_NOT_ENOUGH);
        }

        plusCoinSpendSupport.consume(userId, totalCost, WelfareRewardGranter.BIZ_EXCHANGE_TURNTABLE,
                (long) count, "兑换转盘次数 x" + count);
        welfareRewardGranter.addTurntableChance(userId, count, 1);

        PlusCoinExchangeTurntableVo vo = new PlusCoinExchangeTurntableVo();
        vo.setExchangedCount(count);
        vo.setTurntableChance(welfareRewardGranter.getTurntableChance(userId, 1));
        vo.setTurntableTodayUsed(todayUsed + count);
        return vo;
    }

    private List<PlusCoinExchangeCouponVo> listExchangeCoupons(Long userId, BigDecimal balance) {
        LocalDateTime now = LocalDateTime.now();
        List<CouponTemplate> templates = iCouponTemplateService.list(new LambdaQueryWrapper<CouponTemplate>()
                .eq(CouponTemplate::getReceiveType, RECEIVE_TYPE_EXCHANGE)
                .eq(CouponTemplate::getStatus, TEMPLATE_ENABLED)
                .and(w -> w.isNull(CouponTemplate::getStartTime).or().le(CouponTemplate::getStartTime, now))
                .and(w -> w.isNull(CouponTemplate::getEndTime).or().ge(CouponTemplate::getEndTime, now))
                .orderByAsc(CouponTemplate::getCoinCost)
                .orderByDesc(CouponTemplate::getCreateTime));
        if (CollectionUtils.isEmpty(templates)) {
            return Collections.emptyList();
        }
        return templates.stream()
                .map(template -> toExchangeCouponVo(userId, template, balance))
                .collect(Collectors.toList());
    }

    private PlusCoinExchangeCouponVo toExchangeCouponVo(Long userId, CouponTemplate template, BigDecimal balance) {
        PlusCoinExchangeCouponVo vo = new PlusCoinExchangeCouponVo();
        vo.setTemplateId(template.getId());
        vo.setName(template.getName());
        vo.setAmount(template.getAmount());
        vo.setThreshold(template.getThreshold());
        vo.setCoinCost(defaultCoinCost(template.getCoinCost()));
        vo.setDailyExchangeLimit(defaultDailyLimit(template.getDailyExchangeLimit()));

        int todayCount = plusCoinSpendSupport.countBizToday(userId, WelfareRewardGranter.BIZ_EXCHANGE_COUPON, template.getId());
        int remain = vo.getDailyExchangeLimit() <= 0 ? Integer.MAX_VALUE : Math.max(0, vo.getDailyExchangeLimit() - todayCount);
        vo.setTodayRemain(remain == Integer.MAX_VALUE ? null : remain);

        boolean stockOk = template.getTotalCount() == null || template.getTotalCount() <= 0
                || template.getReceivedCount() == null || template.getReceivedCount() < template.getTotalCount();
        boolean balanceOk = balance.compareTo(BigDecimal.valueOf(vo.getCoinCost())) >= 0;
        boolean dailyOk = vo.getDailyExchangeLimit() <= 0 || todayCount < vo.getDailyExchangeLimit();
        vo.setCanExchange(stockOk && balanceOk && dailyOk && isTemplateValid(template));
        return vo;
    }

    private CouponTemplate requireExchangeTemplate(Long templateId) {
        if (templateId == null) {
            throw new BizException(AppError.COUPON_TEMPLATE_NOT_FOUND);
        }
        CouponTemplate template = iCouponTemplateService.getById(templateId);
        if (template == null || !Objects.equals(template.getReceiveType(), RECEIVE_TYPE_EXCHANGE)) {
            throw new BizException(AppError.PLUS_COIN_EXCHANGE_NOT_AVAILABLE);
        }
        return template;
    }

    private void assertTemplateAvailable(CouponTemplate template) {
        if (!Objects.equals(template.getStatus(), TEMPLATE_ENABLED)) {
            throw new BizException(AppError.PLUS_COIN_EXCHANGE_NOT_AVAILABLE);
        }
        if (!isTemplateValid(template)) {
            throw new BizException(AppError.PLUS_COIN_EXCHANGE_NOT_AVAILABLE);
        }
        if (template.getTotalCount() != null && template.getTotalCount() > 0
                && template.getReceivedCount() != null && template.getReceivedCount() >= template.getTotalCount()) {
            throw new BizException(AppError.PLUS_COIN_EXCHANGE_NOT_AVAILABLE);
        }
        if (template.getCoinCost() == null || template.getCoinCost() <= 0) {
            throw new BizException(AppError.PLUS_COIN_EXCHANGE_NOT_AVAILABLE);
        }
    }

    private boolean isTemplateValid(CouponTemplate template) {
        LocalDateTime now = LocalDateTime.now();
        if (template.getStartTime() != null && now.isBefore(template.getStartTime())) {
            return false;
        }
        return template.getEndTime() == null || !now.isAfter(template.getEndTime());
    }

    private int defaultCoinCost(Integer coinCost) {
        return coinCost == null ? 0 : coinCost;
    }

    private int defaultDailyLimit(Integer dailyLimit) {
        return dailyLimit == null ? 0 : dailyLimit;
    }
}
