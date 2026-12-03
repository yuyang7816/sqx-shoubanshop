package com.sqx.app.welfare.turntable.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.app.welfare.turntable.db.service.IWelfareTurntablePrizeService;
import com.sqx.app.welfare.turntable.domain.entity.WelfareTurntablePrize;
import com.sqx.app.welfare.turntable.domain.vo.TurntableDrawResultVo;
import com.sqx.app.welfare.turntable.domain.vo.TurntablePrizeVo;
import com.sqx.app.welfare.turntable.engine.TurntableDrawEngine;
import com.sqx.app.welfare.turntable.service.TurntableService;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class TurntableServiceImpl implements TurntableService {

    private static final int PRIZE_PLUS_COIN = 1;
    private static final int PRIZE_COUPON = 2;

    @Resource
    private IWelfareTurntablePrizeService iWelfareTurntablePrizeService;
    @Resource
    private WelfareRewardGranter welfareRewardGranter;

    @Override
    public List<TurntablePrizeVo> prizes(int turntableType) {
        return iWelfareTurntablePrizeService.list(buildPrizeQuery(turntableType))
                .stream()
                .map(this::toVo)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Long> chance(Long userId, int turntableType) {
        Map<String, Long> map = new HashMap<>();
        map.put("chance", welfareRewardGranter.getTurntableChance(userId, turntableType));
        map.put("turntableType", (long) turntableType);
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TurntableDrawResultVo draw(Long userId, int turntableType) {
        List<WelfareTurntablePrize> pool = iWelfareTurntablePrizeService.list(buildPrizeQuery(turntableType));
        if (CollectionUtils.isEmpty(pool)) {
            throw new BizException(AppError.WELFARE_TURNTABLE_PRIZE_EMPTY);
        }
        if (!welfareRewardGranter.consumeTurntableChance(userId, turntableType)) {
            throw new BizException(AppError.WELFARE_TURNTABLE_NO_CHANCE);
        }
        WelfareTurntablePrize drawn = TurntableDrawEngine.drawOne(pool);
        try {
            grantPrize(userId, drawn);
        } catch (RuntimeException ex) {
            welfareRewardGranter.addTurntableChance(userId, 1, turntableType);
            throw ex;
        }
        int index = IntStream.range(0, pool.size())
                .filter(i -> pool.get(i).getId().equals(drawn.getId()))
                .findFirst()
                .orElse(0);
        TurntableDrawResultVo result = new TurntableDrawResultVo();
        result.setIndex(index);
        result.setPrize(toVo(drawn));
        result.setRemainingChance(welfareRewardGranter.getTurntableChance(userId, turntableType));
        return result;
    }

    private LambdaQueryWrapper<WelfareTurntablePrize> buildPrizeQuery(int turntableType) {
        return new LambdaQueryWrapper<WelfareTurntablePrize>()
                .eq(WelfareTurntablePrize::getTurntableType, normalizeType(turntableType))
                .orderByAsc(WelfareTurntablePrize::getSort)
                .orderByAsc(WelfareTurntablePrize::getId);
    }

    private int normalizeType(int turntableType) {
        if (turntableType < 1 || turntableType > 3) {
            return 1;
        }
        return turntableType;
    }

    private void grantPrize(Long userId, WelfareTurntablePrize prize) {
        if (prize == null || prize.getPrizeType() == null) {
            return;
        }
        if (prize.getPrizeType() == PRIZE_PLUS_COIN) {
            BigDecimal amount = parsePlusCoinAmount(prize.getPrizeValue());
            welfareRewardGranter.grantPlusCoin(userId, amount, WelfareRewardGranter.BIZ_TURNTABLE, prize.getId(),
                    "转盘奖励：" + prize.getName());
        } else if (prize.getPrizeType() == PRIZE_COUPON) {
            grantCouponPrize(userId, prize);
        }
    }

    private BigDecimal parsePlusCoinAmount(String prizeValue) {
        if (StringUtils.isBlank(prizeValue)) {
            throw new BizException(AppError.WELFARE_TURNTABLE_PRIZE_NOT_FOUND);
        }
        try {
            BigDecimal amount = new BigDecimal(prizeValue.trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new BizException(AppError.WELFARE_TURNTABLE_PRIZE_NOT_FOUND);
            }
            return amount;
        } catch (NumberFormatException ex) {
            throw new BizException(AppError.WELFARE_TURNTABLE_PRIZE_NOT_FOUND);
        }
    }

    private void grantCouponPrize(Long userId, WelfareTurntablePrize prize) {
        if (StringUtils.isBlank(prize.getPrizeValue())) {
            throw new BizException(AppError.WELFARE_TURNTABLE_PRIZE_NOT_FOUND);
        }
        try {
            welfareRewardGranter.grant(userId, WelfareRewardGranter.REWARD_COUPON, prize.getPrizeValue(),
                    WelfareRewardGranter.BIZ_TURNTABLE, prize.getId(), "转盘奖励：" + prize.getName());
        } catch (BizException e) {
            if (e.getErrorCode() != AppError.COUPON_ALREADY_RECEIVED) {
                throw e;
            }
        }
    }

    private TurntablePrizeVo toVo(WelfareTurntablePrize prize) {
        TurntablePrizeVo vo = new TurntablePrizeVo();
        BeanUtils.copyProperties(prize, vo);
        return vo;
    }
}
