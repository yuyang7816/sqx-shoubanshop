package com.sqx.app.welfare.house.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.auth.auth.annotation.OptionalLogin;
import com.sqx.app.welfare.house.domain.bo.*;
import com.sqx.app.welfare.house.domain.vo.WelfareHouseVo;
import com.sqx.app.welfare.house.service.WelfareHouseService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "用户端-赏屋")
@RestController
@RequestMapping("/app/welfare/house")
public class AppWelfareHouseController {

    @Resource
    private WelfareHouseService welfareHouseService;

    @OptionalLogin
    @PostMapping("page")
    @Operation(summary = "赏屋列表")
    public Result<IPage<WelfareHouseVo>> page(@RequestAttribute(required = false) Long userId,
                                                @RequestBody @Validated WelfareHousePageBo bo) {
        return Result.success(welfareHouseService.page(userId, bo));
    }

    @OptionalLogin
    @PostMapping("info")
    @Operation(summary = "赏屋详情")
    public Result<WelfareHouseVo> info(@RequestAttribute(required = false) Long userId,
                                       @RequestBody @Validated WelfareHouseInfoBo bo) {
        return Result.success(welfareHouseService.info(userId, bo));
    }

    @Login
    @PostMapping("create")
    @Operation(summary = "创建赏屋")
    public Result<WelfareHouseVo> create(@RequestAttribute Long userId,
                                         @RequestBody @Validated WelfareHouseCreateBo bo) {
        return Result.success(welfareHouseService.create(userId, bo));
    }

    @Login
    @PostMapping("join")
    @Operation(summary = "参与赏屋")
    public Result<Void> join(@RequestAttribute Long userId, @RequestBody @Validated WelfareHouseJoinBo bo) {
        welfareHouseService.join(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("myCreated")
    @Operation(summary = "我创建的赏屋")
    public Result<IPage<WelfareHouseVo>> myCreated(@RequestAttribute Long userId,
                                                   @RequestBody @Validated WelfareHouseMyCreatedBo bo) {
        return Result.success(welfareHouseService.myCreated(userId, bo));
    }

    @Login
    @PostMapping("draw")
    @Operation(summary = "玩家赏屋开奖（仅创建者）")
    public Result<WelfareHouseVo> draw(@RequestAttribute Long userId,
                                       @RequestBody @Validated WelfareHouseDrawBo bo) {
        return Result.success(welfareHouseService.drawByCreator(userId, bo));
    }
}
