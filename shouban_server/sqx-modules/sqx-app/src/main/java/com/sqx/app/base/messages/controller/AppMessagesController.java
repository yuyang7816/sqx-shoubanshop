package com.sqx.app.base.messages.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.messages.domain.bo.MessagesInfoBo;
import com.sqx.app.base.messages.domain.bo.MessagesPageBo;
import com.sqx.app.base.messages.domain.vo.MessagesVo;
import com.sqx.app.base.messages.service.MessagesService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Map;

/**
 * 用户端-消息
 */
@Tag(name = "用户端-消息", description = "用户端-消息通知")
@RestController
@RequestMapping("/app/messages")
public class AppMessagesController {

    @Resource
    private MessagesService messagesService;

    @Login
    @Operation(summary = "消息列表")
    @ApiResponse(content = @Content(schema = @Schema(implementation = MessagesVo.class)))
    @PostMapping("page")
    public Result<IPage<MessagesVo>> page(@RequestAttribute Long userId,
                                          @RequestBody @Validated MessagesPageBo messagesPageBo) {
        return Result.success(messagesService.pageForUser(userId, messagesPageBo));
    }

    @Login
    @Operation(summary = "消息详情")
    @ApiResponse(content = @Content(schema = @Schema(implementation = MessagesVo.class)))
    @PostMapping("info")
    public Result<MessagesVo> info(@RequestAttribute Long userId,
                                   @RequestBody @Validated MessagesInfoBo messagesInfoBo) {
        return Result.success(messagesService.infoForUser(userId, messagesInfoBo.getId()));
    }

    @Login
    @Operation(summary = "未读数量")
    @PostMapping("unreadCount")
    public Result<Map<String, Long>> unreadCount(@RequestAttribute Long userId) {
        return Result.success(Collections.singletonMap("count", messagesService.unreadCount(userId)));
    }

    @Login
    @Operation(summary = "标记已读")
    @PostMapping("read")
    public Result<Void> read(@RequestAttribute Long userId,
                             @RequestBody @Validated MessagesInfoBo messagesInfoBo) {
        messagesService.markRead(userId, messagesInfoBo.getId());
        return Result.success();
    }

    @Login
    @Operation(summary = "全部已读")
    @PostMapping("readAll")
    public Result<Void> readAll(@RequestAttribute Long userId) {
        messagesService.markAllRead(userId);
        return Result.success();
    }
}
