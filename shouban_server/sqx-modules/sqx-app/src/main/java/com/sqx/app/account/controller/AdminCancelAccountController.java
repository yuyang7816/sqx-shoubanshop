package com.sqx.app.account.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.account.domain.bo.CancelAccountAdminPageBo;
import com.sqx.app.account.domain.bo.CancelAccountInfoBo;
import com.sqx.app.account.domain.bo.CancelAccountProcessBo;
import com.sqx.app.account.domain.vo.CancelAccountVo;
import com.sqx.app.account.service.CancelAccountService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-账号注销", description = "注销申请审核")
@RestController
@RequestMapping("/admin/cancelAccount")
public class AdminCancelAccountController {

    @Resource
    private CancelAccountService cancelAccountService;

    @Operation(summary = "注销申请分页")
    @PostMapping("page")
    public Result<IPage<CancelAccountVo>> page(@RequestBody @Validated CancelAccountAdminPageBo bo) {
        return Result.success(cancelAccountService.adminPage(bo));
    }

    @Operation(summary = "注销申请详情")
    @PostMapping("info")
    public Result<CancelAccountVo> info(@RequestBody @Validated CancelAccountInfoBo bo) {
        return Result.success(cancelAccountService.adminInfo(bo));
    }

    @Operation(summary = "审核注销申请")
    @PostMapping("process")
    public Result<Void> process(@RequestBody @Validated CancelAccountProcessBo bo) {
        cancelAccountService.process(bo);
        return Result.success();
    }
}
