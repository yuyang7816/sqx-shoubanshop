package com.sqx.app.prize.plus.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.prize.plus.domain.bo.PrizePlusInfoBo;
import com.sqx.app.prize.plus.domain.bo.PrizePlusPageBo;
import com.sqx.app.prize.plus.domain.vo.PrizePlusPackVo;
import com.sqx.app.prize.plus.domain.vo.WinBroadcastVo;
import com.sqx.app.prize.plus.service.PlusPrizeService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "用户端-PLUS赏")
@RestController
@RequestMapping("/app/prize/plus")
public class AppPlusPrizeController {

    @Resource
    private PlusPrizeService plusPrizeService;

    @Operation(summary = "套系列表")
    @PostMapping("page")
    public Result<IPage<PrizePlusPackVo>> page(@RequestBody @Validated PrizePlusPageBo bo) {
        return Result.success(plusPrizeService.page(bo));
    }

    @Operation(summary = "套系详情")
    @PostMapping("info")
    public Result<PrizePlusPackVo> info(@RequestBody @Validated PrizePlusInfoBo bo) {
        return Result.success(plusPrizeService.info(bo));
    }

    @Operation(summary = "近期中奖播报")
    @PostMapping("recentWins")
    public Result<List<WinBroadcastVo>> recentWins(@RequestBody @Validated PrizePlusInfoBo bo) {
        return Result.success(plusPrizeService.recentWins(bo));
    }
}
