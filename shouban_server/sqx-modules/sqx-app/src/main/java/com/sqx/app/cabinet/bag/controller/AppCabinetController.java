package com.sqx.app.cabinet.bag.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.cabinet.bag.domain.bo.CabinetListBo;
import com.sqx.app.cabinet.bag.domain.bo.CabinetMoveToDemonBo;
import com.sqx.app.cabinet.bag.domain.vo.CabinetCountVo;
import com.sqx.app.cabinet.bag.domain.vo.CabinetItemVo;
import com.sqx.app.cabinet.bag.service.CabinetBagService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "用户端-赏袋")
@RestController
@RequestMapping("/app/cabinet")
public class AppCabinetController {

    @Resource
    private CabinetBagService cabinetBagService;

    @Login
    @PostMapping("list")
    @Operation(summary = "赏袋列表（支持现货/预售 Tab 筛选）")
    public Result<List<CabinetItemVo>> list(@RequestAttribute Long userId,
                                            @RequestBody(required = false) CabinetListBo bo) {
        return Result.success(cabinetBagService.list(userId, bo));
    }

    @Login
    @PostMapping("count")
    @Operation(summary = "赏袋数量（含现货/预售计数）")
    public Result<CabinetCountVo> count(@RequestAttribute Long userId) {
        return Result.success(cabinetBagService.count(userId));
    }

    @Login
    @PostMapping("moveToDemon")
    @Operation(summary = "批量存入魔王柜")
    public Result<Map<String, Integer>> moveToDemon(@RequestAttribute Long userId,
                                                     @RequestBody @Validated CabinetMoveToDemonBo bo) {
        Map<String, Integer> map = new HashMap<>();
        map.put("count", cabinetBagService.moveToDemon(userId, bo.getItemIds()));
        return Result.success(map);
    }
}
