package com.sqx.app.base.auth.controller;

import com.sqx.app.base.auth.domain.bo.LegacyForgetPwdBO;
import com.sqx.app.base.auth.domain.bo.ResetPasswordBO;
import com.sqx.app.base.auth.service.AppAuthService;
import com.sqx.app.base.verifyCode.domain.entity.VerifyCode;
import com.sqx.app.base.verifyCode.service.VerifyCodeService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 兼容旧版前端路径
 */
@Tag(name = "用户端-登录兼容", description = "兼容旧版前端路径")
@RestController
public class AppLegacyLoginController {

    @Resource
    private AppAuthService appAuthService;
    @Resource
    private VerifyCodeService verifyCodeService;

    @Operation(summary = "发送忘记密码验证码", description = "兼容 uniapp GET /app/Login/sendMsg/{phone}/forget")
    @GetMapping("/app/Login/sendMsg/{phone}/forget")
    public Result<VerifyCode> sendForgetMsg(@PathVariable("phone") String phone) {
        VerifyCode verifyCode = verifyCodeService.sendPhoneCode(phone, "forget");
        return Result.success(verifyCode);
    }

    @Operation(summary = "忘记密码", description = "兼容 uniapp POST /app/Login/forgetPwd，入参 phone/msg/pwd")
    @PostMapping("/app/Login/forgetPwd")
    public Result<Void> forgetPwd(@RequestBody LegacyForgetPwdBO legacyForgetPwdBO) {
        ResetPasswordBO resetPasswordBO = new ResetPasswordBO();
        resetPasswordBO.setPhone(legacyForgetPwdBO.getPhone());
        resetPasswordBO.setCode(legacyForgetPwdBO.getMsg());
        resetPasswordBO.setPassword(legacyForgetPwdBO.getPwd());
        return appAuthService.resetPassword(resetPasswordBO);
    }
}
