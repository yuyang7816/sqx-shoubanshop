package com.sqx.app.base.user.controller;

import com.sqx.app.base.auth.domain.bo.ResetPasswordBO;
import com.sqx.app.base.auth.service.AppAuthService;
import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.base.user.domain.bo.UpdateSendMsgBO;
import com.sqx.app.base.user.domain.bo.UpdateUserBO;
import com.sqx.app.base.user.domain.vo.UserVo;
import com.sqx.app.base.user.service.UserService;
import com.sqx.common.core.domain.Result;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.user.domain.entity.UserEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author chengming
 * @since 2025/4/24
 */
@Tag(name = "用户端-用户", description = "用户端-用户")
@RestController
@RequestMapping(BaseConstant.BASE_APP_PREFIX + "/user")
public class AppUserController {

    @Autowired
    private UserService userService;
    @Autowired
    private AppAuthService appAuthService;

    @Operation(summary = "获取当前登录用户信息")
    @Login
    @GetMapping("info")
    public Result<UserVo> info(@RequestAttribute("userId") Long userId) {
        return userService.info(userId);
    }

    @Operation(summary = "根据id获取用户信息")
    @Login
    @GetMapping("getUserInfoById")
    public Result<UserVo> getUserInfoById(Long userId) {
        return userService.info(userId);
    }

    @Operation(summary = "忘记密码", description = "手机号+验证码重置密码，与 uniapp /app/Login/forgetPwd 语义一致")
    @PostMapping("forgetPassword")
    public Result<Void> forgetPassword(@RequestBody ResetPasswordBO resetPasswordBO) {
        return appAuthService.resetPassword(resetPasswordBO);
    }

    @Operation(summary = "消息通知开关", description = "1开启 2关闭；标准路径 /app/base/user/updateSendMsg，兼容 uniapp /app/user/updateSendMsg")
    @Login
    @PostMapping("updateSendMsg")
    public Result<Void> updateSendMsg(@RequestAttribute("userId") Long userId,
                                      @RequestBody @Validated UpdateSendMsgBO updateSendMsgBO) {
        userService.updateSendMsg(userId, updateSendMsgBO);
        return Result.success();
    }

    @Operation(summary = "修改用户信息")
    @Login
    @PostMapping("update")
    public Result<UserEntity> update(@RequestBody @Validated UpdateUserBO updateUserBO) {
        userService.update(updateUserBO);
        return Result.success();
    }
}
