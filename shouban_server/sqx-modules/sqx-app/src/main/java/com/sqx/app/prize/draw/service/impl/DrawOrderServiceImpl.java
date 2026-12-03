package com.sqx.app.prize.draw.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.pay.business.handler.DrawOrderPayHandler;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.coin.support.PlusCoinDrawConfigSupport;
import com.sqx.app.coin.support.PlusCoinDrawDeductResult;
import com.sqx.app.coin.support.PlusCoinDrawDeductSupport;
import com.sqx.app.coin.support.PlusCoinSpendSupport;
import com.sqx.app.coupon.domain.entity.UserCoupon;
import com.sqx.app.coupon.service.CouponService;
import com.sqx.app.mall.order.support.MallOrderAmountCalculator;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.prize.draw.db.service.IDrawOrderService;
import com.sqx.app.prize.draw.db.service.IDrawResultService;
import com.sqx.app.prize.draw.domain.bo.DrawConfirmChoiceBo;
import com.sqx.app.prize.draw.domain.bo.DrawOrderAdminInfoBo;
import com.sqx.app.prize.draw.domain.bo.DrawOrderAdminPageBo;
import com.sqx.app.prize.draw.domain.bo.DrawOrderCreateBo;
import com.sqx.app.prize.draw.domain.bo.DrawOrderInfoBo;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;
import com.sqx.app.prize.draw.domain.entity.DrawResult;
import com.sqx.app.prize.draw.domain.vo.DrawOrderAdminVo;
import com.sqx.app.prize.draw.domain.vo.DrawOrderPreviewVo;
import com.sqx.app.prize.draw.domain.vo.DrawOrderVo;
import com.sqx.app.prize.draw.domain.vo.DrawResultVo;
import com.sqx.app.prize.draw.enums.DrawOrderStatus;
import com.sqx.app.prize.draw.enums.DrawResultChoice;
import com.sqx.app.prize.draw.enums.DrawType;
import com.sqx.app.prize.draw.engine.FanDrawEngine;
import com.sqx.app.prize.draw.engine.PlusDrawEngine;
import com.sqx.app.prize.plus.db.service.IPrizePlusItemService;
import com.sqx.app.prize.plus.domain.entity.PrizePlusItem;
import com.sqx.app.prize.draw.service.DrawOrderService;
import com.sqx.app.prize.fan.db.service.IPrizeFanBoxService;
import com.sqx.app.prize.fan.db.service.IPrizeFanDrawTierService;
import com.sqx.app.prize.fan.db.service.IPrizeFanPackService;
import com.sqx.app.prize.fan.domain.entity.PrizeFanBox;
import com.sqx.app.prize.fan.domain.entity.PrizeFanDrawTier;
import com.sqx.app.prize.fan.domain.entity.PrizeFanPack;
import com.sqx.app.prize.fan.service.FanPrizeService;
import com.sqx.app.prize.plus.db.service.IPrizePlusDrawTierService;
import com.sqx.app.prize.plus.db.service.IPrizePlusPackService;
import com.sqx.app.prize.plus.domain.entity.PrizePlusDrawTier;
import com.sqx.app.prize.plus.domain.entity.PrizePlusPack;
import com.sqx.app.prize.plus.service.impl.PlusPrizeServiceImpl;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DrawOrderServiceImpl implements DrawOrderService {

    private static final int CABINET_SOURCE_PLUS = 2;
    private static final int CABINET_SOURCE_FAN = 3;
    private static final int PACK_TYPE_WELFARE = 1;

    @Resource
    private IDrawOrderService iDrawOrderService;
    @Resource
    private IDrawResultService iDrawResultService;
    @Resource
    private PlusPrizeServiceImpl plusPrizeService;
    @Resource
    private FanPrizeService fanPrizeService;
    @Resource
    private DrawExecutionServiceImpl drawExecutionService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IPrizePlusPackService iPrizePlusPackService;
    @Resource
    private IPrizePlusDrawTierService iPrizePlusDrawTierService;
    @Resource
    private IPrizePlusItemService iPrizePlusItemService;
    @Resource
    private IPrizeFanPackService iPrizeFanPackService;
    @Resource
    private IPrizeFanDrawTierService iPrizeFanDrawTierService;
    @Resource
    private IPrizeFanBoxService iPrizeFanBoxService;
    @Resource
    private PlusCoinDrawDeductSupport plusCoinDrawDeductSupport;
    @Resource
    private PlusCoinSpendSupport plusCoinSpendSupport;
    @Resource
    private PlusCoinDrawConfigSupport plusCoinDrawConfigSupport;
    @Resource
    private DrawOrderPayHandler drawOrderPayHandler;
    @Resource
    private CouponService couponService;

    @Override
    public DrawOrderPreviewVo preview(Long userId, DrawOrderCreateBo bo) {
        boolean usePlusCoin = Boolean.TRUE.equals(bo.getUsePlusCoin());
        DrawPayContext ctx = buildDrawPayContext(userId, bo, usePlusCoin);
        PlusCoinDrawDeductResult maxDeduct = buildDrawPayContext(userId, bo, true).deduct;
        PlusCoinDrawDeductResult deduct = ctx.deduct;
        DrawOrderPreviewVo vo = new DrawOrderPreviewVo();
        vo.setOriginalAmount(ctx.originalAmount);
        vo.setCouponAmount(ctx.couponAmount);
        vo.setPayAmount(deduct.getPayAmount());
        vo.setPlusCoinUsed(BigDecimal.valueOf(deduct.getTotalCoins()));
        vo.setPlusCoinDeduct(deduct.getOptionalDeductAmount());
        vo.setMaxPlusCoinUsable(maxDeduct.getOptionalCoins());
        vo.setMaxPlusCoinDeduct(maxDeduct.getOptionalDeductAmount());
        vo.setMandatoryCoins(deduct.getMandatoryCoins());
        vo.setWelfarePack(ctx.welfarePack);
        vo.setDrawDeductEnabled(plusCoinDrawConfigSupport.isDrawDeductEnabled());
        vo.setPlusCoinBalance(plusCoinSpendSupport.readBalance(userId));
        vo.setNeedPay(deduct.getPayAmount().compareTo(BigDecimal.ZERO) > 0);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DrawOrderVo create(Long userId, DrawOrderCreateBo bo) {
        DrawType drawType = DrawType.fromCode(bo.getDrawType());
        if (drawType == null) {
            throw new BizException("不支持的抽奖类型");
        }

        DrawPayContext ctx = buildDrawPayContext(userId, bo, Boolean.TRUE.equals(bo.getUsePlusCoin()));
        BigDecimal originalAmount = ctx.originalAmount;
        PlusCoinDrawDeductResult deduct = ctx.deduct;
        validatePlusCoinBalance(userId, deduct.getTotalCoins());

        DrawOrder order = new DrawOrder();
        order.setOrderNo(GenUtil.genOrderNo());
        order.setUserId(userId);
        order.setDrawType(bo.getDrawType());
        order.setPackId(bo.getPackId());
        order.setBoxId(bo.getBoxId());
        order.setDrawCount(bo.getDrawCount());
        order.setOriginalAmount(originalAmount);
        order.setCouponId(ctx.couponId);
        order.setCouponAmount(ctx.couponAmount);
        order.setPlusCoinUsed(BigDecimal.valueOf(deduct.getTotalCoins()));
        order.setPlusCoinDeduct(deduct.getOptionalDeductAmount());
        order.setPayAmount(deduct.getPayAmount());
        order.setStatus(DrawOrderStatus.WAIT_PAY.getCode());
        iDrawOrderService.save(order);

        if (deduct != null && deduct.getTotalCoins() > 0) {
            plusCoinSpendSupport.consume(userId, BigDecimal.valueOf(deduct.getTotalCoins()),
                    WelfareRewardGranter.BIZ_DRAW, order.getId(), "抽奖消耗PLUS币");
        }

        boolean needPay = order.getPayAmount().compareTo(BigDecimal.ZERO) > 0;
        if (!needPay) {
            drawOrderPayHandler.onPaymentSuccess("plus_coin", order.getOrderNo(), "ZERO");
            order = iDrawOrderService.getById(order.getId());
            DrawOrderVo vo = toVo(order, listResults(order.getId()));
            vo.setNeedPay(false);
            return vo;
        }

        DrawOrderVo vo = toVo(order, null);
        vo.setNeedPay(true);
        return vo;
    }

    @Override
    public DrawOrderVo info(Long userId, DrawOrderInfoBo bo) {
        DrawOrder order = getOwnedOrder(userId, bo.getId());
        return toVo(order, listResults(order.getId()));
    }

    @Override
    public DrawOrderVo result(Long userId, DrawOrderInfoBo bo) {
        DrawOrder order = getOwnedOrder(userId, bo.getId());
        if (!Objects.equals(order.getStatus(), DrawOrderStatus.DRAWN.getCode())) {
            throw new BizException(AppError.DRAW_ORDER_STATUS_ERROR);
        }
        return toVo(order, listResults(order.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmChoice(Long userId, DrawConfirmChoiceBo bo) {
        DrawResult result = iDrawResultService.getById(bo.getResultId());
        if (result == null || !Objects.equals(result.getUserId(), userId)) {
            throw new BizException(AppError.DRAW_RESULT_NOT_FOUND);
        }
        if (!Objects.equals(result.getIsDuplicate(), 1)) {
            throw new BizException(AppError.DRAW_RESULT_NOT_FOUND);
        }
        if (!Objects.equals(result.getUserChoice(), DrawResultChoice.PENDING.getCode())) {
            throw new BizException(AppError.DRAW_RESULT_ALREADY_CHOSEN);
        }

        DrawOrder order = iDrawOrderService.getById(result.getDrawOrderId());
        if (order == null || !Objects.equals(order.getStatus(), DrawOrderStatus.DRAWN.getCode())) {
            throw new BizException(AppError.DRAW_ORDER_STATUS_ERROR);
        }

        if (Objects.equals(bo.getChoice(), DrawResultChoice.BUY.getCode())) {
            drawExecutionService.grantToCabinet(order, result);
        } else if (Objects.equals(bo.getChoice(), DrawResultChoice.SKIP.getCode())) {
            result.setUserChoice(DrawResultChoice.SKIP.getCode());
            iDrawResultService.updateById(result);
            drawExecutionService.grantToDemonCabinet(userId, result);
            int source = Objects.equals(order.getDrawType(), DrawType.PLUS.getCode())
                    ? CABINET_SOURCE_PLUS : CABINET_SOURCE_FAN;
            drawExecutionService.saveWinRecord(userId, source, result.getPrizeName() + "（存入魔王柜）",
                    result.getPrizeImage());
        } else {
            throw new BizException("无效的选择");
        }
    }

    @Override
    public DrawOrder getByOrderNo(String orderNo) {
        DrawOrder order = iDrawOrderService.getByOrderNo(orderNo);
        if (order == null) {
            throw new BizException(AppError.DRAW_ORDER_NOT_FOUND);
        }
        return order;
    }

    @Override
    public IPage<DrawOrderAdminVo> adminPage(DrawOrderAdminPageBo bo) {
        // 按套系名称模糊匹配，分别查 plus / fan 包 id
        List<Long> plusPackIds = Collections.emptyList();
        List<Long> fanPackIds = Collections.emptyList();
        if (StringUtils.isNotBlank(bo.getPackName())) {
            plusPackIds = iPrizePlusPackService.list(new LambdaQueryWrapper<PrizePlusPack>()
                            .like(PrizePlusPack::getName, bo.getPackName()))
                    .stream().map(PrizePlusPack::getId).collect(Collectors.toList());
            fanPackIds = iPrizeFanPackService.list(new LambdaQueryWrapper<PrizeFanPack>()
                            .like(PrizeFanPack::getName, bo.getPackName()))
                    .stream().map(PrizeFanPack::getId).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(plusPackIds) && CollectionUtils.isEmpty(fanPackIds)) {
                return PageUtil.initPage(bo.getPage(), bo.getLimit());
            }
        }

        LambdaQueryWrapper<DrawOrder> wrapper = new LambdaQueryWrapper<DrawOrder>()
                .eq(StringUtils.isNotBlank(bo.getOrderNo()), DrawOrder::getOrderNo, bo.getOrderNo())
                .eq(bo.getDrawType() != null, DrawOrder::getDrawType, bo.getDrawType())
                .eq(bo.getStatus() != null, DrawOrder::getStatus, bo.getStatus())
                .orderByDesc(DrawOrder::getCreateTime);

        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            List<UserEntity> users = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                    .eq(UserEntity::getPhone, bo.getUserPhone().trim()));
            if (CollectionUtils.isEmpty(users)) {
                return PageUtil.copyPage(PageUtil.initPage(bo.getPage(), bo.getLimit()), Collections.emptyList());
            }
            Set<Long> userIds = users.stream().map(UserEntity::getUserId).collect(Collectors.toSet());
            wrapper.in(DrawOrder::getUserId, userIds);
        }

        if (StringUtils.isNotBlank(bo.getPackName())) {
            final List<Long> plusIds = plusPackIds;
            final List<Long> fanIds = fanPackIds;
            wrapper.and(w -> {
                if (CollectionUtils.isNotEmpty(plusIds)) {
                    w.or(w2 -> w2.eq(DrawOrder::getDrawType, DrawType.PLUS.getCode())
                            .in(DrawOrder::getPackId, plusIds));
                }
                if (CollectionUtils.isNotEmpty(fanIds)) {
                    w.or(w2 -> w2.eq(DrawOrder::getDrawType, DrawType.FAN.getCode())
                            .in(DrawOrder::getPackId, fanIds));
                }
            });
        }

        IPage<DrawOrder> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        iDrawOrderService.page(page, wrapper);

        return toAdminVoPage(page, false);
    }

    @Override
    public DrawOrderAdminVo adminInfo(DrawOrderAdminInfoBo bo) {
        DrawOrder order = iDrawOrderService.getById(bo.getId());
        if (order == null) {
            throw new BizException(AppError.DRAW_ORDER_NOT_FOUND);
        }
        List<DrawResult> results = listResults(order.getId());
        return toAdminVo(order, results, true);
    }

    private IPage<DrawOrderAdminVo> toAdminVoPage(IPage<DrawOrder> page, boolean withResults) {
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return PageUtil.copyPage(page, Collections.emptyList());
        }
        Set<Long> userIds = page.getRecords().stream().map(DrawOrder::getUserId).collect(Collectors.toSet());
        Map<Long, UserEntity> userMap = CollectionUtils.isEmpty(userIds) ? Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));

        List<DrawOrderAdminVo> vos = page.getRecords().stream()
                .map(o -> {
                    DrawOrderAdminVo vo = toAdminVo(o, withResults ? listResults(o.getId()) : null, false);
                    vo.setUserId(o.getUserId());
                    UserEntity user = userMap.get(o.getUserId());
                    if (user != null) {
                        vo.setUserName(user.getUserName());
                        vo.setUserPhone(user.getPhone());
                    }
                    return vo;
                })
                .collect(Collectors.toList());
        return PageUtil.copyPage(page, vos);
    }

    private DrawOrderAdminVo toAdminVo(DrawOrder order, List<DrawResult> results, boolean mapUser) {
        DrawOrderAdminVo vo = new DrawOrderAdminVo();
        BeanUtils.copyProperties(order, vo);
        vo.setUserId(order.getUserId());
        if (CollectionUtils.isNotEmpty(results)) {
            vo.setResults(results.stream().map(result -> {
                DrawResultVo rv = new DrawResultVo();
                BeanUtils.copyProperties(result, rv);
                return rv;
            }).collect(Collectors.toList()));
        }
        if (mapUser && order.getUserId() != null) {
            vo.setUserId(order.getUserId());
            UserEntity user = iUserService.getById(order.getUserId());
            if (user != null) {
                vo.setUserName(user.getUserName());
                vo.setUserPhone(user.getPhone());
            }
        }
        if (DrawType.PLUS.getCode() == order.getDrawType()) {
            PrizePlusPack pack = iPrizePlusPackService.getById(order.getPackId());
            if (pack != null) {
                vo.setPackName(pack.getName());
            }
        } else if (DrawType.FAN.getCode() == order.getDrawType()) {
            PrizeFanPack pack = iPrizeFanPackService.getById(order.getPackId());
            if (pack != null) {
                vo.setPackName(pack.getName());
            }
            PrizeFanBox box = iPrizeFanBoxService.getById(order.getBoxId());
            if (box != null) {
                vo.setBoxNo(box.getBoxNo());
            }
        }
        return vo;
    }

    @Override
    public List<DrawResultVo> listPendingDuplicates(Long userId) {
        List<DrawResult> list = iDrawResultService.list(new LambdaQueryWrapper<DrawResult>()
                .eq(DrawResult::getUserId, userId)
                .eq(DrawResult::getIsDuplicate, 1)
                .eq(DrawResult::getUserChoice, DrawResultChoice.PENDING.getCode())
                .orderByAsc(DrawResult::getId));
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list.stream().map(result -> {
            DrawResultVo vo = new DrawResultVo();
            BeanUtils.copyProperties(result, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    private BigDecimal calcPlusAmount(PrizePlusPack pack, int drawCount) {
        PrizePlusDrawTier tier = iPrizePlusDrawTierService.getOne(new LambdaQueryWrapper<PrizePlusDrawTier>()
                .eq(PrizePlusDrawTier::getPackId, pack.getId())
                .eq(PrizePlusDrawTier::getDrawCount, drawCount)
                .eq(PrizePlusDrawTier::getVisible, 1));
        if (tier != null && tier.getPrice() != null) {
            return tier.getPrice();
        }
        if (drawCount == 1) {
            return pack.getPriceSingle();
        }
        if (drawCount == 5 && pack.getPriceFive() != null) {
            return pack.getPriceFive();
        }
        if (drawCount == 10 && pack.getPriceTen() != null) {
            return pack.getPriceTen();
        }
        throw new BizException(AppError.INVALID_DRAW_COUNT);
    }

    private BigDecimal calcFanAmount(Long userId, PrizeFanPack pack, Long boxId, int drawCount) {
        if (drawCount <= 0) {
            throw new BizException(AppError.INVALID_DRAW_COUNT);
        }
        int remainTotal = FanDrawEngine.remainTotal(fanPrizeService.listAvailableItems(boxId));
        if (drawCount > remainTotal) {
            throw new BizException(AppError.STOCK_NOT_ENOUGH);
        }
        PrizeFanDrawTier tier = iPrizeFanDrawTierService.getOne(new LambdaQueryWrapper<PrizeFanDrawTier>()
                .eq(PrizeFanDrawTier::getPackId, pack.getId())
                .eq(PrizeFanDrawTier::getDrawCount, drawCount)
                .eq(PrizeFanDrawTier::getVisible, 1));
        if (tier != null && tier.getPrice() != null) {
            return tier.getPrice();
        }
        if (drawCount == remainTotal && remainTotal > 0) {
            PrizeFanDrawTier allTier = iPrizeFanDrawTierService.getOne(new LambdaQueryWrapper<PrizeFanDrawTier>()
                    .eq(PrizeFanDrawTier::getPackId, pack.getId())
                    .eq(PrizeFanDrawTier::getDrawCount, 0)
                    .eq(PrizeFanDrawTier::getVisible, 1));
            if (allTier == null) {
                throw new BizException(AppError.INVALID_DRAW_COUNT);
            }
            int unlockDraws = pack.getAllUnlockDraws() != null && pack.getAllUnlockDraws() > 0
                    ? pack.getAllUnlockDraws() : 10;
            if (fanPrizeService.countUserDrawCount(userId, boxId) < unlockDraws) {
                throw new BizException(AppError.FAN_ALL_NOT_UNLOCKED);
            }
            return pack.getPriceSingle().multiply(BigDecimal.valueOf(drawCount));
        }
        if (drawCount == 1) {
            return pack.getPriceSingle();
        }
        if (pack.getPriceSingle() != null) {
            return pack.getPriceSingle().multiply(BigDecimal.valueOf(drawCount));
        }
        throw new BizException(AppError.INVALID_DRAW_COUNT);
    }

    private PlusDrawCalc calcPlusDraw(Long userId, DrawOrderCreateBo bo, boolean usePlusCoin) {
        PrizePlusPack pack = plusPrizeService.getOnShelfPack(bo.getPackId());
        BigDecimal originalAmount = calcPlusAmount(pack, bo.getDrawCount());
        boolean welfarePack = Objects.equals(pack.getPackType(), PACK_TYPE_WELFARE);
        int plusCoinCost = pack.getPlusCoinCost() != null ? pack.getPlusCoinCost() : 0;
        PlusDrawCalc calc = new PlusDrawCalc();
        calc.originalAmount = originalAmount;
        calc.welfarePack = welfarePack;
        calc.pack = pack;
        calc.withUse = plusCoinDrawDeductSupport.calculate(userId, originalAmount, bo.getDrawCount(),
                usePlusCoin, welfarePack, plusCoinCost);
        calc.withoutUse = plusCoinDrawDeductSupport.calculate(userId, originalAmount, bo.getDrawCount(),
                false, welfarePack, plusCoinCost);
        return calc;
    }

    private DrawPayContext buildDrawPayContext(Long userId, DrawOrderCreateBo bo, boolean usePlusCoin) {
        DrawType drawType = DrawType.fromCode(bo.getDrawType());
        if (drawType == null) {
            throw new BizException("不支持的抽奖类型");
        }
        BigDecimal originalAmount;
        boolean welfarePack = false;
        int plusCoinCost = 0;
        int drawCount = bo.getDrawCount() == null ? 1 : bo.getDrawCount();
        if (drawType == DrawType.PLUS) {
            PrizePlusPack pack = plusPrizeService.getOnShelfPack(bo.getPackId());
            validatePlusDrawStock(bo.getPackId(), drawCount);
            originalAmount = calcPlusAmount(pack, drawCount);
            welfarePack = Objects.equals(pack.getPackType(), PACK_TYPE_WELFARE);
            plusCoinCost = pack.getPlusCoinCost() != null ? pack.getPlusCoinCost() : 0;
        } else if (drawType == DrawType.FAN) {
            if (bo.getBoxId() == null) {
                throw new BizException("请选择抽奖箱");
            }
            PrizeFanPack pack = fanPrizeService.getOnShelfPack(bo.getPackId());
            fanPrizeService.getAvailableBox(bo.getBoxId());
            originalAmount = calcFanAmount(userId, pack, bo.getBoxId(), drawCount);
        } else {
            throw new BizException("不支持的抽奖类型");
        }

        UserCoupon coupon = couponService.validateForOrder(userId, bo.getCouponId(), originalAmount);
        BigDecimal couponAmount = coupon == null ? BigDecimal.ZERO : coupon.getAmount();
        Long couponId = coupon == null ? null : coupon.getId();
        BigDecimal cashBase = MallOrderAmountCalculator.calcPayAmount(originalAmount, BigDecimal.ZERO, couponAmount);

        PlusCoinDrawDeductResult baseDeduct = plusCoinDrawDeductSupport.calculate(
                userId, cashBase, drawCount, usePlusCoin, welfarePack, plusCoinCost);
        DrawPayContext ctx = new DrawPayContext();
        ctx.originalAmount = originalAmount;
        ctx.couponAmount = couponAmount;
        ctx.couponId = couponId;
        ctx.welfarePack = welfarePack;
        ctx.deduct = baseDeduct;
        return ctx;
    }

    private static final class DrawPayContext {
        private BigDecimal originalAmount;
        private BigDecimal couponAmount;
        private Long couponId;
        private boolean welfarePack;
        private PlusCoinDrawDeductResult deduct;
    }

    private void validatePlusDrawStock(Long packId, int drawCount) {
        List<PrizePlusItem> items = iPrizePlusItemService.list(new LambdaQueryWrapper<PrizePlusItem>()
                .eq(PrizePlusItem::getPackId, packId));
        Integer remainTotal = PlusDrawEngine.remainTotal(items);
        if (remainTotal != null && drawCount > remainTotal) {
            throw new BizException(AppError.STOCK_NOT_ENOUGH);
        }
    }

    private void validatePlusCoinBalance(Long userId, int totalCoins) {
        if (totalCoins <= 0) {
            return;
        }
        if (plusCoinSpendSupport.readBalance(userId).compareTo(BigDecimal.valueOf(totalCoins)) < 0) {
            throw new BizException(AppError.PLUS_COIN_BALANCE_NOT_ENOUGH);
        }
    }

    private static class PlusDrawCalc {
        private BigDecimal originalAmount;
        private PlusCoinDrawDeductResult withUse;
        private PlusCoinDrawDeductResult withoutUse;
        private boolean welfarePack;
        private PrizePlusPack pack;
    }

    private List<DrawResult> listResults(Long orderId) {
        return iDrawResultService.list(new LambdaQueryWrapper<DrawResult>()
                .eq(DrawResult::getDrawOrderId, orderId)
                .orderByAsc(DrawResult::getId));
    }

    private DrawOrder getOwnedOrder(Long userId, Long orderId) {
        DrawOrder order = iDrawOrderService.getById(orderId);
        if (order == null || !Objects.equals(order.getUserId(), userId)) {
            throw new BizException(AppError.DRAW_ORDER_NOT_FOUND);
        }
        return order;
    }

    private DrawOrderVo toVo(DrawOrder order, List<DrawResult> results) {
        DrawOrderVo vo = new DrawOrderVo();
        BeanUtils.copyProperties(order, vo);
        vo.setNeedPay(order.getPayAmount() != null && order.getPayAmount().compareTo(BigDecimal.ZERO) > 0
                && Objects.equals(order.getStatus(), DrawOrderStatus.WAIT_PAY.getCode()));
        if (CollectionUtils.isNotEmpty(results)) {
            vo.setResults(results.stream().map(result -> {
                DrawResultVo resultVo = new DrawResultVo();
                BeanUtils.copyProperties(result, resultVo);
                return resultVo;
            }).collect(Collectors.toList()));
        }
        return vo;
    }
}
