package com.sqx.app.base.user.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.user.domain.bo.UpdateSendMsgBO;
import com.sqx.app.base.user.service.UserService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 兼容旧版 /app/user 路径
 */
@Tag(name = "用户端-用户兼容", description = "兼容旧版前端路径")
@RestController
@RequestMapping("/app/user")
public class AppLegacyUserController {

    @Resource
    private UserService userService;

    @Operation(summary = "消息通知开关", description = "1开启 2关闭；兼容 uniapp POST /app/user/updateSendMsg")
    @Login
    @PostMapping("updateSendMsg")
    public Result<Void> updateSendMsg(@RequestAttribute Long userId, @RequestBody @Validated UpdateSendMsgBO updateSendMsgBO) {
        userService.updateSendMsg(userId, updateSendMsgBO);
        return Result.success();
    }
}
