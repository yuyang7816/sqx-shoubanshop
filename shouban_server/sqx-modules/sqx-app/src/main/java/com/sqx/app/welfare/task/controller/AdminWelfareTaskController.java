package com.sqx.app.welfare.task.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.welfare.task.domain.bo.*;
import com.sqx.app.welfare.task.domain.vo.WelfareTaskAdminVo;
import com.sqx.app.welfare.task.domain.vo.WelfareTaskCategoryVo;
import com.sqx.app.welfare.task.service.WelfareTaskAdminService;
import com.sqx.app.welfare.task.service.WelfareTaskCategoryService;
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

@Tag(name = "管理端-福利任务")
@RestController
@RequestMapping("/admin/welfare/task")
public class AdminWelfareTaskController {

    @Resource
    private WelfareTaskAdminService welfareTaskAdminService;
    @Resource
    private WelfareTaskCategoryService welfareTaskCategoryService;

    @Operation(summary = "任务类型列表（固定3种）")
    @PostMapping("category/list")
    public Result<List<WelfareTaskCategoryVo>> categoryList() {
        return Result.success(welfareTaskCategoryService.listAll());
    }

    @Operation(summary = "更新任务类型名称")
    @PostMapping("category/updateNames")
    public Result<Void> categoryUpdateNames(@RequestBody @Validated WelfareTaskCategoryUpdateBo bo) {
        welfareTaskCategoryService.updateNames(bo);
        return Result.success();
    }

    @Operation(summary = "任务分页")
    @PostMapping("page")
    public Result<IPage<WelfareTaskAdminVo>> page(@RequestBody @Validated WelfareTaskAdminPageBo bo) {
        return Result.success(welfareTaskAdminService.page(bo));
    }

    @Operation(summary = "任务详情")
    @PostMapping("info")
    public Result<WelfareTaskAdminVo> info(@RequestBody @Validated WelfareTaskAdminInfoBo bo) {
        return Result.success(welfareTaskAdminService.info(bo));
    }

    @Operation(summary = "新增任务")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated WelfareTaskAdminSaveBo bo) {
        welfareTaskAdminService.save(bo);
        return Result.success();
    }

    @Operation(summary = "更新任务")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated WelfareTaskAdminUpdateBo bo) {
        welfareTaskAdminService.update(bo);
        return Result.success();
    }

    @Operation(summary = "删除任务")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated WelfareTaskAdminInfoBo bo) {
        welfareTaskAdminService.delete(bo);
        return Result.success();
    }
}
