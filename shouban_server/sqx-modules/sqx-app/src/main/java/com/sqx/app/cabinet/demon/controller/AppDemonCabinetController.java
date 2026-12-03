package com.sqx.app.cabinet.demon.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.cabinet.demon.domain.bo.DemonRestoreBo;
import com.sqx.app.cabinet.demon.domain.vo.DemonCabinetItemVo;
import com.sqx.app.cabinet.demon.service.DemonCabinetService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "用户端-魔王柜")
@RestController
@RequestMapping("/app/cabinet/demon")
public class AppDemonCabinetController {

    @Resource
    private DemonCabinetService demonCabinetService;

    @Login
    @PostMapping("list")
    @Operation(summary = "魔王柜列表")
    public Result<List<DemonCabinetItemVo>> list(@RequestAttribute Long userId) {
        return Result.success(demonCabinetService.list(userId));
    }

    @Login
    @PostMapping("count")
    @Operation(summary = "魔王柜数量")
    public Result<Map<String, Long>> count(@RequestAttribute Long userId) {
        Map<String, Long> map = new HashMap<>();
        map.put("count", demonCabinetService.count(userId));
        return Result.success(map);
    }

    @Login
    @PostMapping("restore")
    @Operation(summary = "恢复至赏袋")
    public Result<Map<String, Integer>> restore(@RequestAttribute Long userId,
                                                @RequestBody @Validated DemonRestoreBo bo) {
        Map<String, Integer> map = new HashMap<>();
        map.put("count", demonCabinetService.restore(userId, bo.getItemIds()));
        return Result.success(map);
    }
}
