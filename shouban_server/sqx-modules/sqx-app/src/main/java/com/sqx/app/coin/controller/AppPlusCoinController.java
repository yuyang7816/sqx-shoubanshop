package com.sqx.app.coin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.coin.domain.bo.PlusCoinExchangeCouponBo;
import com.sqx.app.coin.domain.bo.PlusCoinExchangeTurntableBo;
import com.sqx.app.coin.domain.bo.PlusCoinLedgerPageBo;
import com.sqx.app.coin.domain.vo.PlusCoinBalanceVo;
import com.sqx.app.coin.domain.vo.PlusCoinDrawConfigVo;
import com.sqx.app.coin.domain.vo.PlusCoinExchangeConfigVo;
import com.sqx.app.coin.domain.vo.PlusCoinExchangeTurntableVo;
import com.sqx.app.coin.domain.vo.PlusCoinLedgerVo;
import com.sqx.app.coin.service.PlusCoinExchangeService;
import com.sqx.app.coin.service.PlusCoinService;
import com.sqx.app.coin.support.PlusCoinDrawConfigSupport;
import com.sqx.app.coin.support.PlusCoinSpendSupport;
import com.sqx.app.coupon.domain.vo.UserCouponVo;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "用户端-PLUS币")
@RestController
@RequestMapping("/app/plusCoin")
public class AppPlusCoinController {

    @Resource
    private PlusCoinService plusCoinService;
    @Resource
    private PlusCoinExchangeService plusCoinExchangeService;
    @Resource
    private PlusCoinDrawConfigSupport plusCoinDrawConfigSupport;
    @Resource
    private PlusCoinSpendSupport plusCoinSpendSupport;

    @Login
    @GetMapping("balance")
    @Operation(summary = "余额")
    public Result<PlusCoinBalanceVo> balance(@RequestAttribute Long userId) {
        return Result.success(plusCoinService.balance(userId));
    }

    @Login
    @PostMapping("ledger/page")
    @Operation(summary = "收支明细")
    public Result<IPage<PlusCoinLedgerVo>> ledgerPage(@RequestAttribute Long userId,
                                                      @RequestBody @Validated PlusCoinLedgerPageBo bo) {
        return Result.success(plusCoinService.ledgerPage(userId, bo));
    }

    @Login
    @PostMapping("invite/page")
    @Operation(summary = "邀请奖励明细")
    public Result<IPage<PlusCoinLedgerVo>> invitePage(@RequestAttribute Long userId,
                                                       @RequestBody @Validated PlusCoinLedgerPageBo bo) {
        return Result.success(plusCoinService.inviteLedgerPage(userId, bo));
    }

    @Login
    @GetMapping("draw/config")
    @Operation(summary = "抽奖 PLUS 币抵扣配置")
    public Result<PlusCoinDrawConfigVo> drawConfig(@RequestAttribute Long userId) {
        PlusCoinDrawConfigVo vo = new PlusCoinDrawConfigVo();
        vo.setEnabled(plusCoinDrawConfigSupport.isDrawDeductEnabled());
        vo.setCoinsPerYuan(plusCoinDrawConfigSupport.coinsPerYuan());
        vo.setMaxCoinsPerOrder(plusCoinDrawConfigSupport.maxCoinsPerOrder());
        vo.setMaxDeductRatio(plusCoinDrawConfigSupport.maxDeductRatio());
        vo.setDailyMaxCoins(plusCoinDrawConfigSupport.dailyMaxCoins());
        vo.setBalance(plusCoinSpendSupport.readBalance(userId));
        return Result.success(vo);
    }

    @Login
    @GetMapping("exchange/config")
    @Operation(summary = "PLUS币兑换配置（优惠券/转盘）")
    public Result<PlusCoinExchangeConfigVo> exchangeConfig(@RequestAttribute Long userId) {
        return Result.success(plusCoinExchangeService.config(userId));
    }

    @Login
    @PostMapping("exchange/coupon")
    @Operation(summary = "PLUS币兑换优惠券")
    public Result<UserCouponVo> exchangeCoupon(@RequestAttribute Long userId,
                                               @RequestBody @Validated PlusCoinExchangeCouponBo bo) {
        return Result.success(plusCoinExchangeService.exchangeCoupon(userId, bo));
    }

    @Login
    @PostMapping("exchange/turntable")
    @Operation(summary = "PLUS币兑换转盘次数")
    public Result<PlusCoinExchangeTurntableVo> exchangeTurntable(@RequestAttribute Long userId,
                                                                 @RequestBody @Validated PlusCoinExchangeTurntableBo bo) {
        return Result.success(plusCoinExchangeService.exchangeTurntable(userId, bo));
    }
}
