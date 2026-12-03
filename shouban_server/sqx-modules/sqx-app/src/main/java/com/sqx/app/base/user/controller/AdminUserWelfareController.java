package com.sqx.app.base.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.base.user.domain.bo.AdminUserPlusCoinAdjustBo;
import com.sqx.app.base.user.domain.bo.AdminUserTurntableAdjustBo;
import com.sqx.app.coin.domain.bo.AdminInvitePlusCoinPageBo;
import com.sqx.app.coin.domain.vo.AdminInvitePlusCoinVo;
import com.sqx.app.coin.service.PlusCoinService;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.Map;

@Tag(name = "管理端-用户福利")
@RestController
@RequestMapping(BaseConstant.BASE_ADMIN_PREFIX + "/user/welfare")
public class AdminUserWelfareController {

    @Resource
    private WelfareRewardGranter welfareRewardGranter;
    @Resource
    private PlusCoinService plusCoinService;

    @Operation(summary = "查询用户转盘次数")
    @GetMapping("turntable/chance")
    public Result<Map<String, Long>> turntableChance(@NotNull(message = "用户id不能为空") Long userId) {
        Map<String, Long> map = new HashMap<>();
        map.put("chance", welfareRewardGranter.getTurntableChance(userId, 1));
        map.put("autumn", welfareRewardGranter.getTurntableChance(userId, 1));
        map.put("super", welfareRewardGranter.getTurntableChance(userId, 2));
        map.put("weekly", welfareRewardGranter.getTurntableChance(userId, 3));
        return Result.success(map);
    }

    @Operation(summary = "调整用户转盘次数")
    @PostMapping("turntable/adjust")
    public Result<Map<String, Long>> adjustTurntable(@RequestBody @Validated AdminUserTurntableAdjustBo bo) {
        int turntableType = welfareRewardGranter.normalizeTurntableType(bo.getTurntableType());
        welfareRewardGranter.adjustTurntableChance(bo.getUserId(), bo.getDelta(), turntableType);
        Map<String, Long> map = new HashMap<>();
        map.put("chance", welfareRewardGranter.getTurntableChance(bo.getUserId(), turntableType));
        map.put("autumn", welfareRewardGranter.getTurntableChance(bo.getUserId(), 1));
        map.put("super", welfareRewardGranter.getTurntableChance(bo.getUserId(), 2));
        map.put("weekly", welfareRewardGranter.getTurntableChance(bo.getUserId(), 3));
        return Result.success(map);
    }

    @Operation(summary = "调整用户 PLUS 币")
    @PostMapping("plusCoin/adjust")
    public Result<Void> adjustPlusCoin(@RequestBody @Validated AdminUserPlusCoinAdjustBo bo) {
        welfareRewardGranter.adjustPlusCoin(bo.getUserId(), bo.getDelta(), bo.getRemark());
        return Result.success();
    }

    @Operation(summary = "查询用户 PLUS 币余额")
    @GetMapping("plusCoin/balance")
    public Result<?> plusCoinBalance(@NotNull(message = "用户id不能为空") Long userId) {
        return Result.success(plusCoinService.balance(userId));
    }

    @Operation(summary = "邀请 PLUS 币流水")
    @PostMapping("plusCoin/invite/page")
    public Result<IPage<AdminInvitePlusCoinVo>> invitePlusCoinPage(
            @RequestBody @Validated AdminInvitePlusCoinPageBo bo) {
        return Result.success(plusCoinService.adminInviteLedgerPage(bo));
    }
}
