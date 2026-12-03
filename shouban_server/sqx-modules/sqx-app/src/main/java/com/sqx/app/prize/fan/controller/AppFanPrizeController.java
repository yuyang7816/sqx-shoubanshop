package com.sqx.app.prize.fan.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.prize.fan.domain.bo.*;
import com.sqx.app.prize.fan.domain.vo.PrizeFanBoxVo;
import com.sqx.app.prize.fan.domain.vo.PrizeFanPackVo;
import com.sqx.app.prize.fan.service.FanPrizeService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "用户端-一番赏")
@RestController
@RequestMapping("/app/prize/fan")
public class AppFanPrizeController {

    @Resource
    private FanPrizeService fanPrizeService;

    @Operation(summary = "套系列表")
    @PostMapping("page")
    public Result<IPage<PrizeFanPackVo>> page(@RequestBody @Validated PrizeFanPageBo bo) {
        return Result.success(fanPrizeService.page(bo));
    }

    @Operation(summary = "套系详情")
    @PostMapping("info")
    public Result<PrizeFanPackVo> info(@RequestBody @Validated PrizeFanInfoBo bo) {
        return Result.success(fanPrizeService.info(bo));
    }

    @Operation(summary = "指定箱详情")
    @PostMapping("box/info")
    public Result<PrizeFanBoxVo> boxInfo(@RequestAttribute(required = false) Long userId,
                                         @RequestBody @Validated PrizeFanBoxInfoBo bo) {
        return Result.success(fanPrizeService.boxInfo(bo, userId));
    }

    @Operation(summary = "箱列表面板")
    @PostMapping("box/list")
    public Result<List<PrizeFanBoxVo>> boxList(@RequestBody @Validated PrizeFanBoxListBo bo) {
        return Result.success(fanPrizeService.boxList(bo));
    }
}
