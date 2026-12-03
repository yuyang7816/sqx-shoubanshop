package com.sqx.app.welfare.turntable.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.welfare.turntable.domain.bo.*;
import com.sqx.app.welfare.turntable.domain.vo.TurntablePrizeVo;
import com.sqx.app.welfare.turntable.domain.vo.WelfareTurntableTypeVo;
import com.sqx.app.welfare.turntable.service.WelfareTurntableAdminService;
import com.sqx.app.welfare.turntable.service.WelfareTurntableTypeService;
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

@Tag(name = "管理端-转盘配置")
@RestController
@RequestMapping("/admin/welfare/turntable")
public class AdminWelfareTurntableController {

    @Resource
    private WelfareTurntableAdminService welfareTurntableAdminService;
    @Resource
    private WelfareTurntableTypeService welfareTurntableTypeService;

    @Operation(summary = "转盘类型列表（固定3种）")
    @PostMapping("type/list")
    public Result<List<WelfareTurntableTypeVo>> typeList() {
        return Result.success(welfareTurntableTypeService.listAll());
    }

    @Operation(summary = "更新转盘类型名称")
    @PostMapping("type/updateNames")
    public Result<Void> typeUpdateNames(@RequestBody @Validated WelfareTurntableTypeUpdateBo bo) {
        welfareTurntableTypeService.updateNames(bo);
        return Result.success();
    }

    @Operation(summary = "转盘奖品分页")
    @PostMapping("page")
    public Result<IPage<TurntablePrizeVo>> page(@RequestBody @Validated WelfareTurntableAdminPageBo bo) {
        return Result.success(welfareTurntableAdminService.page(bo));
    }

    @Operation(summary = "转盘奖品列表")
    @PostMapping("list")
    public Result<List<TurntablePrizeVo>> list(@RequestBody(required = false) WelfareTurntableAdminPageBo bo) {
        return Result.success(welfareTurntableAdminService.listAll(bo));
    }

    @Operation(summary = "转盘奖品详情")
    @PostMapping("info")
    public Result<TurntablePrizeVo> info(@RequestBody @Validated WelfareTurntableAdminInfoBo bo) {
        return Result.success(welfareTurntableAdminService.info(bo));
    }

    @Operation(summary = "新增转盘奖品")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated WelfareTurntableAdminSaveBo bo) {
        welfareTurntableAdminService.save(bo);
        return Result.success();
    }

    @Operation(summary = "更新转盘奖品")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated WelfareTurntableAdminUpdateBo bo) {
        welfareTurntableAdminService.update(bo);
        return Result.success();
    }

    @Operation(summary = "删除转盘奖品")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated WelfareTurntableAdminInfoBo bo) {
        welfareTurntableAdminService.delete(bo);
        return Result.success();
    }

    @Operation(summary = "批量保存转盘概率")
    @PostMapping("saveProbability")
    public Result<Void> saveProbability(@RequestBody @Validated WelfareTurntableProbabilitySaveBo bo) {
        welfareTurntableAdminService.saveProbability(bo);
        return Result.success();
    }
}
