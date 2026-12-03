package com.sqx.app.welfare.turntable.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.welfare.turntable.domain.bo.TurntableTypeBo;
import com.sqx.app.welfare.turntable.domain.vo.TurntableDrawResultVo;
import com.sqx.app.welfare.turntable.domain.vo.TurntablePrizeVo;
import com.sqx.app.welfare.turntable.domain.vo.WelfareTurntableTypeVo;
import com.sqx.app.welfare.turntable.service.TurntableService;
import com.sqx.app.welfare.turntable.service.WelfareTurntableTypeService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Tag(name = "用户端-福利转盘")
@RestController
@RequestMapping("/app/welfare/turntable")
public class AppWelfareTurntableController {

    @Resource
    private TurntableService turntableService;
    @Resource
    private WelfareTurntableTypeService welfareTurntableTypeService;

    @PostMapping("type/list")
    @Operation(summary = "转盘类型列表（固定3种）")
    public Result<List<WelfareTurntableTypeVo>> typeList() {
        return Result.success(welfareTurntableTypeService.listAll());
    }

    @Login
    @PostMapping("prizes")
    @Operation(summary = "奖品列表")
    public Result<List<TurntablePrizeVo>> prizes(@RequestBody(required = false) TurntableTypeBo bo) {
        TurntableTypeBo safeBo = bo == null ? new TurntableTypeBo() : bo;
        return Result.success(turntableService.prizes(safeBo.resolveType()));
    }

    @Login
    @PostMapping("chance")
    @Operation(summary = "可用次数")
    public Result<Map<String, Long>> chance(@RequestAttribute Long userId,
                                            @RequestBody(required = false) TurntableTypeBo bo) {
        TurntableTypeBo safeBo = bo == null ? new TurntableTypeBo() : bo;
        return Result.success(turntableService.chance(userId, safeBo.resolveType()));
    }

    @Login
    @PostMapping("draw")
    @Operation(summary = "抽奖")
    public Result<TurntableDrawResultVo> draw(@RequestAttribute Long userId,
                                              @RequestBody(required = false) TurntableTypeBo bo) {
        TurntableTypeBo safeBo = bo == null ? new TurntableTypeBo() : bo;
        return Result.success(turntableService.draw(userId, safeBo.resolveType()));
    }
}
