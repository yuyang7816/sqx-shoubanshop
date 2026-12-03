package com.sqx.app.mall.order.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.coin.db.service.IPlusCoinLedgerService;
import com.sqx.app.coin.domain.entity.PlusCoinLedger;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Slf4j
@Component
public class MallOrderPlusCoinFreightSupport {

    @Resource
    private IPlusCoinLedgerService iPlusCoinLedgerService;
    @Resource
    private WelfareRewardGranter welfareRewardGranter;

    public void refundIfNeeded(MallOrder order, String reason) {
        if (order == null || order.getId() == null || order.getUserId() == null) {
            return;
        }
        BigDecimal plusCoinUsed = order.getPlusCoinUsed();
        if (plusCoinUsed == null || plusCoinUsed.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        if (isPlusCoinRefunded(order.getId())) {
            return;
        }
        long spent = iPlusCoinLedgerService.count(new LambdaQueryWrapper<PlusCoinLedger>()
                .eq(PlusCoinLedger::getUserId, order.getUserId())
                .eq(PlusCoinLedger::getDirection, 2)
                .eq(PlusCoinLedger::getBizType, WelfareRewardGranter.BIZ_MALL_FREIGHT)
                .eq(PlusCoinLedger::getBizId, order.getId()));
        if (spent <= 0) {
            return;
        }
        welfareRewardGranter.grantPlusCoin(
                order.getUserId(),
                plusCoinUsed,
                WelfareRewardGranter.BIZ_MALL_FREIGHT,
                order.getId(),
                StringUtils.defaultIfBlank(reason, "商城运费PLUS币退回") + "：" + order.getOrderNo());
        log.info("商城运费PLUS币退回: orderId={}, userId={}, amount={}",
                order.getId(), order.getUserId(), plusCoinUsed);
    }

    private boolean isPlusCoinRefunded(Long orderId) {
        return iPlusCoinLedgerService.count(new LambdaQueryWrapper<PlusCoinLedger>()
                .eq(PlusCoinLedger::getBizType, WelfareRewardGranter.BIZ_MALL_FREIGHT)
                .eq(PlusCoinLedger::getBizId, orderId)
                .eq(PlusCoinLedger::getDirection, 1)) > 0;
    }
}
