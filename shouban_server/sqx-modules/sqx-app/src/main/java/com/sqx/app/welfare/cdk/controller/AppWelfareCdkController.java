package com.sqx.app.welfare.cdk.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.welfare.cdk.domain.bo.CdkRedeemBo;
import com.sqx.app.welfare.cdk.domain.vo.CdkRedeemVo;
import com.sqx.app.welfare.cdk.service.CdkRedeemService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "用户端-CDK兑换")
@RestController
@RequestMapping("/app/welfare/cdk")
public class AppWelfareCdkController {

    @Resource
    private CdkRedeemService cdkRedeemService;

    @Login
    @PostMapping("redeem")
    @Operation(summary = "兑换")
    public Result<CdkRedeemVo> redeem(@RequestAttribute Long userId, @RequestBody @Validated CdkRedeemBo bo) {
        return Result.success(cdkRedeemService.redeem(userId, bo));
    }
}
