package com.sqx.app.customer.chat.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.customer.chat.domain.bo.CustomerChatHistoryBo;
import com.sqx.app.customer.chat.domain.bo.CustomerChatSendBo;
import com.sqx.app.customer.chat.domain.vo.CustomerChatMessageVo;
import com.sqx.app.customer.chat.domain.vo.CustomerChatSummaryVo;
import com.sqx.app.customer.chat.service.CustomerChatService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "用户端-在线客服")
@RestController
@RequestMapping("/app/customer-chat")
public class AppCustomerChatController {

    @Resource
    private CustomerChatService customerChatService;

    @Login
    @Operation(summary = "发送消息")
    @PostMapping("send")
    public Result<CustomerChatMessageVo> send(@RequestAttribute Long userId,
                                              @RequestBody @Validated CustomerChatSendBo bo) {
        return Result.success(customerChatService.sendFromUser(userId, bo));
    }

    @Login
    @Operation(summary = "聊天记录")
    @PostMapping("history")
    public Result<List<CustomerChatMessageVo>> history(@RequestAttribute Long userId,
                                                        @RequestBody(required = false) CustomerChatHistoryBo bo) {
        CustomerChatHistoryBo query = bo == null ? new CustomerChatHistoryBo() : bo;
        return Result.success(customerChatService.userHistory(userId, query));
    }

    @Login
    @Operation(summary = "会话摘要")
    @PostMapping("summary")
    public Result<CustomerChatSummaryVo> summary(@RequestAttribute Long userId) {
        return Result.success(customerChatService.userSummary(userId));
    }

    @Login
    @Operation(summary = "标记客服消息已读")
    @PostMapping("read")
    public Result<Void> read(@RequestAttribute Long userId) {
        customerChatService.markReadByUser(userId);
        return Result.success();
    }
}
