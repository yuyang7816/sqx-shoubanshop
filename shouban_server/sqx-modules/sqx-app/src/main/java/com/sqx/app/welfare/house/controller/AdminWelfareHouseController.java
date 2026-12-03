package com.sqx.app.welfare.house.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.welfare.house.domain.bo.*;
import com.sqx.app.welfare.house.domain.vo.WelfareHouseVo;
import com.sqx.app.welfare.house.service.WelfareHouseService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-赏屋")
@RestController
@RequestMapping("/admin/welfare/house")
public class AdminWelfareHouseController {

    @Resource
    private WelfareHouseService welfareHouseService;

    @Operation(summary = "赏屋分页")
    @PostMapping("page")
    public Result<IPage<WelfareHouseVo>> page(@RequestBody @Validated WelfareHouseAdminPageBo bo) {
        return Result.success(welfareHouseService.adminPage(bo));
    }

    @Operation(summary = "赏屋详情")
    @PostMapping("info")
    public Result<WelfareHouseVo> info(@RequestBody @Validated WelfareHouseInfoBo bo) {
        return Result.success(welfareHouseService.adminInfo(bo));
    }

    @Operation(summary = "新增官方赏屋")
    @PostMapping("save")
    public Result<WelfareHouseVo> save(@RequestBody @Validated WelfareHouseAdminSaveBo bo) {
        return Result.success(welfareHouseService.adminSave(bo));
    }

    @Operation(summary = "更新赏屋")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated WelfareHouseAdminUpdateBo bo) {
        welfareHouseService.adminUpdate(bo);
        return Result.success();
    }

    @Operation(summary = "删除草稿赏屋")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated WelfareHouseInfoBo bo) {
        welfareHouseService.adminDelete(bo);
        return Result.success();
    }

    @Operation(summary = "赏屋开奖")
    @PostMapping("draw")
    public Result<WelfareHouseVo> draw(@RequestBody @Validated WelfareHouseAdminDrawBo bo) {
        return Result.success(welfareHouseService.adminDraw(bo));
    }
}
