package com.sqx.app.account.controller;

import com.sqx.app.account.domain.bo.CancelAccountCommitBO;
import com.sqx.app.account.service.CancelAccountService;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "用户端-账号注销")
@RestController
@RequestMapping("/app/cancelAccount")
public class AppCancelAccountController {

    @Resource
    private CancelAccountService cancelAccountService;

    @Login
    @Operation(summary = "提交注销申请", description = "需登录；提交后进入3天冷静期，冷静期结束后自动注销")
    @PostMapping("commit")
    public Result<Void> commit(@RequestAttribute Long userId, @RequestBody CancelAccountCommitBO bo) {
        cancelAccountService.commit(userId, bo);
        return Result.success();
    }
}
