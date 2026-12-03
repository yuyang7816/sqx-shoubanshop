package com.sqx.app.welfare.task.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.welfare.task.domain.bo.WelfareTaskClaimBo;
import com.sqx.app.welfare.task.domain.bo.WelfareTaskListBo;
import com.sqx.app.welfare.task.domain.bo.WelfareTaskReportBo;
import com.sqx.app.welfare.task.domain.vo.WelfareTaskCategoryVo;
import com.sqx.app.welfare.task.domain.vo.WelfareTaskVo;
import com.sqx.app.welfare.task.service.WelfareTaskCategoryService;
import com.sqx.app.welfare.task.service.WelfareTaskService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "用户端-福利任务")
@RestController
@RequestMapping("/app/welfare/task")
public class AppWelfareTaskController {

    @Resource
    private WelfareTaskService welfareTaskService;
    @Resource
    private WelfareTaskCategoryService welfareTaskCategoryService;

    @PostMapping("category/list")
    @Operation(summary = "任务类型列表（固定3种）")
    public Result<List<WelfareTaskCategoryVo>> categoryList() {
        return Result.success(welfareTaskCategoryService.listAll());
    }

    @Login
    @PostMapping("list")
    @Operation(summary = "任务列表（支持按分类筛选）")
    public Result<List<WelfareTaskVo>> list(@RequestAttribute Long userId,
                                            @RequestBody(required = false) WelfareTaskListBo bo) {
        return Result.success(welfareTaskService.list(userId, bo == null ? new WelfareTaskListBo() : bo));
    }

    @Login
    @PostMapping("claim")
    @Operation(summary = "领取任务奖励")
    public Result<Void> claim(@RequestAttribute Long userId, @RequestBody @Validated WelfareTaskClaimBo bo) {
        welfareTaskService.claim(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("report")
    @Operation(summary = "上报任务完成")
    public Result<Void> report(@RequestAttribute Long userId, @RequestBody @Validated WelfareTaskReportBo bo) {
        welfareTaskService.report(userId, bo);
        return Result.success();
    }
}
