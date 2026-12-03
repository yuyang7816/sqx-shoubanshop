package com.sqx.app.welfare.cdk.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.welfare.cdk.domain.bo.*;
import com.sqx.app.welfare.cdk.domain.vo.WelfareCdkAdminVo;
import com.sqx.app.welfare.cdk.service.WelfareCdkAdminService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-CDK")
@RestController
@RequestMapping("/admin/welfare/cdk")
public class AdminWelfareCdkController {

    @Resource
    private WelfareCdkAdminService welfareCdkAdminService;

    @Operation(summary = "CDK 分页")
    @PostMapping("page")
    public Result<IPage<WelfareCdkAdminVo>> page(@RequestBody @Validated WelfareCdkAdminPageBo bo) {
        return Result.success(welfareCdkAdminService.page(bo));
    }

    @Operation(summary = "CDK 详情")
    @PostMapping("info")
    public Result<WelfareCdkAdminVo> info(@RequestBody @Validated WelfareCdkAdminInfoBo bo) {
        return Result.success(welfareCdkAdminService.info(bo));
    }

    @Operation(summary = "新增 CDK")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated WelfareCdkAdminSaveBo bo) {
        welfareCdkAdminService.save(bo);
        return Result.success();
    }

    @Operation(summary = "更新 CDK")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated WelfareCdkAdminUpdateBo bo) {
        welfareCdkAdminService.update(bo);
        return Result.success();
    }

    @Operation(summary = "删除 CDK")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated WelfareCdkAdminInfoBo bo) {
        welfareCdkAdminService.delete(bo);
        return Result.success();
    }
}
